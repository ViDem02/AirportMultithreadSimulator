package com.Airport.Airplanes.Airplane;

import com.Airport.Infrastructure.InfrastructureManager.InfrastructureManager;
import com.Airport.Tower.Tower;
import com.GUI.SharedVariables.GuiKept;
import com.GUI.UI.Actuators.Actuator;
import com.GUI.UI.Actuators.ActuatorManager;
import com.GUI.UI.GuiSliders.GUISlider;
import com.GUI.UI.GuiSliders.GUISliderManager;
import com.GUI.UI.Masks.AirplaneMask;
import com.GUI.UI.Masks.Mask;
import com.GUI.UI.Masks.MaskManager;
import com.GUI.UI.VisualContainerMonitor.VisualContainerMonitor;
import com.Passengers.StandardLocations;
import com.Utilities.Clock.OLD.ClockV1;
import com.Utilities.Clock.V2.ClockV2;
import com.Utilities.Containers.PassengerContainer;
import com.Utilities.IDs.Id;
import com.Utilities.Semaphore.NonStandardBooleanSemaphore;
import com.Utilities.Statistics.SimulationStatistics;

public class Airplane implements  Runnable{

    private String name;

    private final int RANGE = 10;

    private GuiKept<StandardLocations> origin;
    private GuiKept<StandardLocations> destination;
    private GuiKept<Integer> spawnTime;
    private ClockV2 clockV2;

    private int maxPeople;
    PassengerContainer passengers;
    private InfrastructureManager infrastructureManager;

    private GuiKept<String> airplaneState = new GuiKept<>(StandardAirplaneStates.JUST_SPAWNED.toString());

    private Id id;

    private Tower tower;



    private int timesOfOperation;

    private Actuator actuator;
    private GUISlider guiSlider;

    private NonStandardBooleanSemaphore semaphore;
    private final SimulationStatistics statistics;


    public Airplane(
            String name,
            StandardLocations origin,
            StandardLocations destination,
            int spawnTime,
            int maxPeople,
            PassengerContainer passengersGiven,
            InfrastructureManager infrastructureManager,
            int timesOfOperation,
            Tower tower,
            Id id,
            ClockV2 clockV2,
            ActuatorManager actuators,
            GUISliderManager sliders,
            MaskManager<Mask> maskMaskManager,
            SimulationStatistics statistics
            ) {

        this.clockV2 = clockV2;
        this.statistics = statistics;
        this.tower = tower;
        this.name = name;
        this.origin =       new GuiKept<>(origin);
        this.destination =  new GuiKept<>(destination);
        this.spawnTime =    new GuiKept<>(spawnTime);
        this.maxPeople = maxPeople;
        this.timesOfOperation = timesOfOperation;
        this.infrastructureManager = infrastructureManager;
        this.id = id;
        this.actuator = new Actuator(name, name, true, actuators);

        int min = timesOfOperation - RANGE;
        if ( min <= 0) min = 1;


        this.guiSlider = new GUISlider(name + " TIMES OF OP", name, min, timesOfOperation+RANGE, timesOfOperation, sliders);

        this.passengers = new PassengerContainer("[AIR] " + name);
        VisualContainerMonitor monitor = new VisualContainerMonitor(maxPeople, this.passengers);

        this.passengers.transfer(passengersGiven);



        maskMaskManager.add(new AirplaneMask(name, id, this.origin, this.destination, this.spawnTime, this.airplaneState, monitor, guiSlider, actuator));

    }


    public void timingAndRoutineOperations(){
        actuator.waitTrue();
        clockV2.sleepTicks(guiSlider.getValue());
    }

    
    
    @Override
    public void run() {
        statistics.aircraftStarted();
        try {
            clockV2.waitExactClockTime(spawnTime.get());
            this.setAirplaneState(StandardAirplaneStates.APPROACHING);
            timingAndRoutineOperations();
            this.setAirplaneState(StandardAirplaneStates.WAITING_LANDING);
            Id runwayId = tower.requestLanding(this);
            timingAndRoutineOperations();
            this.setAirplaneState(StandardAirplaneStates.LANDING + " ON RWY " + infrastructureManager.accessRunway(this.id, runwayId).getName());
            infrastructureManager.accessRunway(this.id, runwayId).land();

            timingAndRoutineOperations();
            tower.exitFromRunway(this, runwayId);
            this.setAirplaneState(StandardAirplaneStates.LANDED);


            timingAndRoutineOperations();
            this.setAirplaneState(StandardAirplaneStates.WAITING_GATE);
            Id gateId = tower.requestGate(this);
            timingAndRoutineOperations();
            this.setAirplaneState(StandardAirplaneStates.AT_GATE + " " + infrastructureManager.accessGate(this.id, gateId).getName());
            infrastructureManager.accessGate(this.id, gateId).requestPassengerDrop(this.passengers, this.id);
            timingAndRoutineOperations();
            passengers.transfer(infrastructureManager.accessGate(this.id, gateId).requestPassengersByDestination(this.destination.get(), this.id, this.maxPeople));
            timingAndRoutineOperations();
            tower.exitFromGate(this, gateId);
            this.setAirplaneState(StandardAirplaneStates.TAXIING);

            timingAndRoutineOperations();
            this.setAirplaneState(StandardAirplaneStates.WAITING_TAKEOFF);
            runwayId = tower.requestTakeoff(this);
            timingAndRoutineOperations();
            this.setAirplaneState(StandardAirplaneStates.TAKING_OFF + " ON RWY " + infrastructureManager.accessRunway(this.id, runwayId).getName());
            infrastructureManager.accessRunway(this.id, runwayId).takeOff();
            timingAndRoutineOperations();
            tower.declareAirborne(this, runwayId);
            this.setAirplaneState(StandardAirplaneStates.DEPARTING);

            timingAndRoutineOperations();
            this.setAirplaneState(StandardAirplaneStates.GONE);
            statistics.aircraftCompleted();

        } catch (Exception e) {
            statistics.aircraftCompleted();
            e.printStackTrace();
        }
    }

    public String getAirplaneState() {
        return airplaneState.get();
    }

    public Id getId() {
        return id;
    }

    public void setAirplaneState(StandardAirplaneStates airplaneState) {
        this.airplaneState.set(airplaneState.toString());
    }

    public void setAirplaneState(String string) {
        this.airplaneState.set(string);
    }

    public PassengerContainer getPassengers() {
        return passengers;
    }

    @Override
    public String toString() {
        return "Airplane{" +
                "name='" + name + '\'' +
                ", origin=" + origin +
                ", destination=" + destination +
                ", id=" + id +
                '}';
    }
}
