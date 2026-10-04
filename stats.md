# Airport Multithread Simulator — Statistics

## Current configured workload

| Metric | Value |
|---|---:|
| Configured aircraft | 3 |
| Configured gates | 2 |
| Configured runways | 2 |
| Gate capacity | 400 passengers per gate |
| Total gate capacity | 800 passengers |
| Total runway capacity | 2 aircraft assignments |
| Aircraft spawn time | 10 simulated ticks each |
| Aircraft passenger capacity | 100 each |
| Tower operation time | 2 simulated ticks |
| Gate operation times | 5 and 6 simulated ticks |
| Runway operation times | 7 and 8 simulated ticks |
| Aircraft operation-time default | 3 simulated ticks |

## Normal application thread statistics

| Thread category | Count |
|---|---:|
| Aircraft threads | 3 |
| Gate worker threads | 2 |
| Runway worker threads | 2 |
| Simulation clock thread | 1 |
| Statistics reporter thread | 1 |
| **Application-managed threads** | **9** |

The count excludes Swing/AWT framework threads and legacy test classes that are not part of the normal `com.Main` execution path.

## Resource statistics

| Resource type | Instances | Capacity per instance | Total capacity |
|---|---:|---:|---:|
| Gates | 2 | 1 aircraft | 2 aircraft |
| Runways | 2 | 1 aircraft | 2 aircraft |

## Expected normal workload

| Operation | Requests per aircraft | Configured aircraft | Expected requests |
|---|---:|---:|---:|
| Runway acquisition | 2 | 3 | 6 |
| Gate acquisition | 1 | 3 | 3 |
| Aircraft completion | 1 | 3 | 3 |

The six runway requests consist of one landing and one takeoff request per aircraft. The three gate requests consist of one gate request per aircraft.

## Synchronization statistics

| Mechanism | Count in normal resource path | Purpose |
|---|---:|---|
| `QuantitySemaphore` | 2 resource pools | Blocks aircraft when no gate or runway is available |
| `QuantityKeptArrayList` | 2 resource pools | Stores available gates and runways |
| `BooleanSemaphore` | 1 gate operation request | Signals gate work |
| `NonStandardBooleanSemaphore` | Gate/runway operation state | Coordinates operation completion and actuator state |
| `synchronized` / `wait()` / `notify()` | Used by custom semaphores and clock | Mutual exclusion and blocking |

## Runtime statistics

The instrumented collector writes these values to `statistics.csv` after all three aircraft finish:

| Runtime metric | Result |
|---|---|
| Configured aircraft | 3 |
| Started aircraft | 3 |
| Completed aircraft | 3 |
| Maximum concurrent aircraft | 3 threads |
| Wall-clock execution time | 112.123596208 seconds |
| Aircraft throughput per second | 0.026756187827178797 |
| Runway request count | 6 |
| Runway average wait | 2.5 simulated ticks |
| Runway median wait | 0.0 simulated ticks |
| Runway p95 wait | 15.0 simulated ticks |
| Runway maximum wait | 15 simulated ticks |
| Runway average wall-clock wait | 2509.4452848333335 milliseconds |
| Runway median wall-clock wait | 0.011792 milliseconds |
| Runway p95 wall-clock wait | 15056.576792 milliseconds |
| Gate request count | 3 |
| Gate average wait | 2.3333333333333335 simulated ticks |
| Gate median wait | 0.0 simulated ticks |
| Gate p95 wait | 7.0 simulated ticks |
| Gate maximum wait | 7 simulated ticks |
| Gate average wall-clock wait | 2340.8133753333336 milliseconds |
| Gate median wall-clock wait | 0.048334 milliseconds |
| Gate p95 wall-clock wait | 7022.381375 milliseconds |

## Measurement status

Measured by executing the CLI-only entry point:

```bash
java -cp "out/production/AirportMultithreadSimulator:lib/*" com.MainCli
```

The CLI entry point enables the simulation clock explicitly. The GUI normally enables this actuator through its control panel; without that action, aircraft remain blocked waiting for simulated time to advance.

The generated raw result is [`statistics.csv`](statistics.csv).

## Results interpretation

The strongest verified results from the recorded run are:

| Result | Value | Qualification |
|---|---:|---|
| Application-managed threads | 9 | 3 aircraft, 4 resource workers, 1 clock, and 1 statistics reporter |
| Resource acquisitions | 9 | 6 runway requests and 3 gate requests |
| Maximum runway wait | 15 simulated ticks | Observed under the configured workload |
| Aircraft completed | 3/3 | All configured aircraft completed |

The maximum concurrent aircraft value of 3 is the number of active aircraft tasks, not evidence of execution on three CPU cores. The 112.123596208-second duration includes simulated clock delays and configured operation times; it is wall-clock elapsed time, not 112 seconds of CPU computation. The throughput value is specific to this workload.

The recorded p95 values are based on only six runway requests and three gate requests. With samples this small, the p95 is effectively the maximum observed wait and should not be presented as a general performance guarantee or emphasized as a CV claim.

## Controlled workload benchmark

The benchmark experiment keeps the resource configuration fixed at two gates and two runways and varies aircraft count:

| Workload | Aircraft | Gates | Runways | Repetitions |
|---|---:|---:|---:|---:|
| A | 3 | 2 | 2 | 10 |
| B | 10 | 2 | 2 | 10 |
| C | 25 | 2 | 2 | 10 |
| D | 50 | 2 | 2 | 10 |

Each run records completion rate, wall-clock execution time, throughput, mean wait, p95 wait, and maximum wait. Raw rows are stored in [`benchmark_airport.csv`](benchmark_airport.csv). Results should be summarized by workload using median execution time and median waiting metrics; p95 values should be interpreted alongside their request counts.

The experiment is automated by [`run_benchmark.py`](run_benchmark.py). It prints progress for every run, uses an isolated temporary configuration and output directory for each execution, and records unsuccessful executions with an explicit status:

```bash
python3 run_benchmark.py
```

For a quick trial:

```bash
python3 run_benchmark.py --workloads 3 10 --repetitions 1 --clock-ms 10
```

The default benchmark uses a fixed 10 ms clock interval for practical runtime. This differs from the normal 1000 ms GUI default and is recorded in the `resource_configuration` CSV column.

## Benchmark results

The completed benchmark produced 40 attempted rows. Results below use the median of valid repetitions where `completed_operations` equals the requested aircraft count. Resource configuration was fixed at two gates, two runways, and a 10 ms clock interval.

| Aircraft | Valid repetitions | Completion rate among attempts | Median elapsed (ms) | Median throughput (aircraft/s) | Median mean wait (ms) | Median p95 wait (ms) | Median maximum wait (simulated ticks) |
|---:|---:|---:|---:|---:|---:|---:|---:|
| 3 | 10/10 | 100% | 1,234.3235 | 2.430483 | 29.313731 | 133.701073 | 15 |
| 10 | 10/10 | 100% | 3,090.2465 | 3.235991 | 325.356824 | 767.624386 | 84 |
| 25 | 10/10 | 100% | 7,680.1560 | 3.255144 | 1,306.131530 | 2,318.909750 | 295 |
| 50 | 10/10 | 100% | 15,263.1485 | 3.275864 | 2,938.152905 | 4,770.538907 | 624 |

All 40 attempted rows completed the requested workload. Every row has `status=success`, and the configured aircraft count matches the requested workload. The raw rows remain in [`benchmark_airport.csv`](benchmark_airport.csv) for auditability.

The runtime output file is:

```text
statistics.csv
```

The benchmark-results file is:

```text
benchmark_airport.csv
```
