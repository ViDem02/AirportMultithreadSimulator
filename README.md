# Airport Multithread Simulator

An educational, portfolio-ready Java project simulating core airport operations (arrivals, departures, gate/runway allocation, passenger flow) using multithreading, custom concurrency primitives, and real-time Swing GUIs for monitoring and interaction.

## 1. Key Highlights
- **Multithreaded Simulation**: Each airplane, gate, runway and clock component runs as an independent thread (via `Thread` wrapping `Runnable` entities like `Airplane`, `Gate`, `Runway`).
- **Custom Concurrency Layer**: Purpose-built semaphore implementations (`Semaphore`, `QuantitySemaphore`) showcase classic `wait()`/`notify()` coordination and controlled resource contention.
- **Dynamic Resource Management**: `Tower` arbitrates landing, takeoff, gate assignment and releases using internal timing (slider-adjustable) and queues (`QuantityKeptArrayList`).
- **Config-Driven World**: JSON (`ConfigFiles/config.json`) defines passengers, gates, runways, flights, tower parameters—loaded via Gson.
- **GUI Monitoring & Control**: Modular Swing panels (Status Keepers, Sliders, Actuators, Masks) surface live system state and allow interactive manipulation of timings and control toggles.
- **Runtime Statistics**: A completion report records configured/completed aircraft, peak concurrent aircraft threads, runway and gate waiting time, wall-clock execution time, and throughput.
- **Extensible Architecture**: Managers encapsulate creation, identification (`Id` system), and lifecycle of domain entities to ease feature extension.

## 2. High-Level Architecture
```
+------------------------------+        +---------------------------+
|          Main (entry)        |        |        config.json        |
|  Builds managers, clocks     |        |  World setup parameters   |
|  Starts airplane threads     |        +-------------+-------------+
|  Spawns SCP GUI              |                      |
+---------------+--------------+                      v
                |                          +-----------------------+
                v                          |      FileManager      |
      +-------------------+                |  Gson -> GeneralFile  |
      |    Tower           |<--------------+-----------------------+
      |  Timing + Ops GUI  |           Provides structured options
      +----+-----------+---+
           |           |
           |           | assigns / revokes
           |           v
           |    +-------------+    passengers flow
           |    |Infrastructure|<------------------+
           |    |  Manager    |                    |
           |    +------+------+                    |
           |           |                           |
           v           v                           |
   +-----------+  +----------+                     |
   |  Runways  |  |  Gates   |                     |
   +-----------+  +----------+                     |
           ^           ^                           |
           |           |                           |
           |           |                           v
         +------------------+           +-----------------------+
         |  AirplaneManager  |----->    |  PassengerManager     |
         |  Creates planes   |          |  Spawns passengers    |
         +------------------+           +-----------------------+
                 |
                 v threads
            +----------+
            | Airplane |
            +----------+
```

### Core Modules
- `com.Airport.Airplanes.*` – Plane entities + `AirplaneManager` (flight schedule ingestion & thread start).
- `com.Airport.Infrastructure.*` – Gate / Runway objects coordinated by `InfrastructureManager`.
- `com.Airport.Tower.*` – Central orchestrator (`Tower`) performing timed operations (landing/takeoff/gate assignment) with GUI feedback.
- `com.Passengers.*` – Passenger generation and location-based transfers using `PassengerManager` & `PassengerContainer`.
- `com.Utilities.*` – Shared utilities: IDs, Files (`FileManager` + Gson models), custom Semaphores, Clocks (`ClockV2`, `ClockTimerV2`).
- `com.GUI.*` – Swing-based visualization & interaction: Status Keepers, Sliders, Actuators, Masks.

## 3. Concurrency Model
| Aspect | Implementation | Purpose |
|--------|----------------|---------|
| Mutual Exclusion | `synchronized` methods in custom semaphores | Ensure resource reservation integrity |
| Blocking Wait | `wait()` loops on `value == 0` | Thread suspension until resource availability |
| Notification | `notify()` upon `releaseResource()` | Wake waiting threads without busy-wait |
| Resource Pools | `QuantityKeptArrayList` + custom semaphores | Controlled gate/runway allocation |
| Temporal Control | `ClockV2.sleepTicks(int)` | Deterministic, adjustable simulated time slices |
| Adjustable Timing | `GUISlider` linked to operations (e.g. Tower) | Live tuning of process durations |

The `Tower` acts as a serialized orchestrator: requests (landing, gate, takeoff) block while it “approves” via `waitOp()` (sleep governed by slider value), then associates or releases resources atomically.

## 4. Configuration (`config.json`)
Excerpt:
```json
{
  "passengerOptions": [{"name": "BostonPassenger", "destination": "BOSTON", "qta": 2}],
  "gateOptions": [{"name": "gate1", "timeForOperation": "5", "maxPassengers": "400"}],
  "runwayOptions": [{"name": "runway1", "timeForOperation": "7"}],
  "flightScheduleOptions": [{"airplaneName": "FIRST_FLIGHT", "origin": "BOSTON", "destination": "DALLAS", "maxPassengers": "100", "timesOfOperation": "3", "spawnTime": "10"}],
  "towerOptions": {"name": "tower1", "timeOfOperation": 2}
}
```

Edit this file to:
- Add/remove gates or runways (`timeForOperation` influences each structure’s processing duration).
- Define flight schedules including spawn time, cyclic operation count, passenger manifests.
- Tune tower operation base time.

Validation is defensive (enum fallbacks like `JSON_NON_STANDARD_LOCATION` prevent crashes on unknown strings).

## 5. Build & Run
### Prerequisites
- Java JDK 17+ (project uses standard language features; earlier versions may still work but 17 is recommended).
- Gson (already included at `lib/gson-2.3.jar`).
- (Optional) JavaFX jars present (`javafx-base-16-ea+1*`), but current GUI uses Swing only.

### Compile (macOS / Linux)
```bash
mkdir -p out
javac -cp lib/gson-2.3.jar -d out $(find src -name "*.java")
```

### Run
```bash
java -cp out:lib/gson-2.3.jar com.Main
```

### Windows Adaptation
Replace the classpath separator `:` with `;`:
```bat
java -cp out;lib\gson-2.3.jar com.Main
```

### IDE (IntelliJ IDEA)
1. Open the project root ( `.iml` file present ).
2. Mark `src/` as Source Root.
3. Add `lib/gson-2.3.jar` to Project Libraries.
4. Run `com.Main`.

## 6. Extensibility Guidelines
- **Add New Flight**: Append a `flightScheduleOptions` entry; set `spawnTime`, `timesOfOperation`, passengers manifest.
- **Add Resources**: Extend `gateOptions` or `runwayOptions` arrays; increase throughput and contention complexity.
- **Custom Timing**: Introduce new sliders by creating `GUISlider` instances and wiring them into managers.
- **Monitoring**: Add new `StatusKeeper` instances to visualize additional state (e.g., average wait time, throughput).
- **Statistics report**: After all configured aircraft reach `GONE`, the manager writes `statistics.csv` in the process working directory. Run from the project root so `ConfigFiles/config.json` is found. The CSV contains:
  - configured, started, and completed aircraft;
  - peak concurrent aircraft threads;
  - average and maximum simulated-clock wait for runway and gate acquisition;
  - average wall-clock wait for those resources;
  - total wall-clock execution time and aircraft throughput per second.
  Repeat concurrency experiments by changing `flightScheduleOptions` in `ConfigFiles/config.json` and preserving each generated CSV under a distinct name.
- **Advanced States**: Re-enable or expand commented `PhaseChecker` validations to enforce stricter lifecycle state transitions.
- **Persistence**: Replace in-memory containers with database-backed repositories for long-running simulations.

## 7. Possible Improvements / Roadmap
- Replace manual thread management with an `ExecutorService` for structured lifecycle control.
- Introduce discrete-event simulation scheduling (priority queue of events) instead of sleep-based ticks.
- Add statistics dashboard (aggregated delays, utilization percentages, passenger wait times).
- Implement tower conflict resolution (prioritization / fairness strategies).
- GUI modernization using JavaFX or a web-based frontend (REST/WebSocket updates).
- Unit tests (JUnit) for semaphore correctness and scheduling invariants.
- Scenario scripting layer (load multiple config files sequentially).

## 8. Project Structure (Selected)
```
src/com/Main.java                    – Entry point
src/com/Airport/Tower/Tower.java      – Coordination logic & timing
src/com/Airport/Airplanes/...         – Airplane entity + manager
src/com/Airport/Infrastructure/...    – Gates, Runways, Terminal, manager
src/com/Passengers/PassengerManager.java – Passenger creation & transfer
src/com/Utilities/Semaphore/*.java    – Custom semaphore primitives
src/com/GUI/*                         – Interactive Swing components
ConfigFiles/config.json               – Simulation scenario definitions
lib/gson-2.3.jar                      – JSON parsing
```

## 9. Design Principles
- **Separation of Concerns**: Managers isolate initialization and indexing; domain objects handle behavior.
- **Observability**: GUIs reflect live state changes (value setters propagate to linked labels/components).
- **Deterministic Timing**: Central clock abstraction facilitates consistent simulated progression.
- **Graceful Degradation**: Fallback enums / try-catch for malformed config entries.

## 10. License
No license selected yet. For open-source portfolio distribution, consider adding `MIT` for simplicity or `Apache-2.0` if you want explicit patent grants. Let me know and I can add the file.

## 11. Credits
Developed as a learning and showcase project in multithreaded simulation, GUI design, and configuration-driven architecture.

---
Feel free to request a condensed version or an Italian translation if needed.
