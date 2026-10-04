package com.Airport.Tower;

import com.Airport.Airplanes.Airplane.Airplane;
import com.Airport.Airplanes.Airplane.StandardAirplaneStates;
import com.Airport.Infrastructure.InfrastructureManager.InfrastructureManager;
import com.Airport.Infrastructure.Structures.Gate.Gate;
import com.Airport.Infrastructure.Structures.Runway.Runway;
import com.GUI.SharedVariables.GuiKept;
import com.GUI.UI.Actuators.Actuator;
import com.GUI.UI.Actuators.ActuatorManager;
import com.GUI.UI.GuiSliders.GUISlider;
import com.GUI.UI.GuiSliders.GUISliderManager;
import com.GUI.UI.Masks.Mask;
import com.GUI.UI.Masks.MaskManager;
import com.GUI.UI.Masks.TowerMask;
import com.Utilities.CheckPhase.PhaseChecker;
import com.Utilities.Clock.V2.ClockV2;
import com.Utilities.Containers.QuantityKeptArrayList;
import com.Utilities.Files.FileManager;
import com.Utilities.Files.FilesStructures.GeneralFile;
import com.Utilities.Files.FilesStructures.TowerOptions;
import com.Utilities.IDs.Id;
import com.Utilities.IDs.IdAuthors;
import com.Utilities.IDs.IdPrefixes;
import com.Utilities.Statistics.SimulationStatistics;

public class Tower {

    private final int RANGE = 10;


    private ClockV2 sleepClock;
    private InfrastructureManager infrastructureManager;
    private QuantityKeptArrayList<Gate> gates = new QuantityKeptArrayList<>();
    private QuantityKeptArrayList<Runway> runways = new QuantityKeptArrayList<>();
    private String name;

    private GuiKept<StandardTowerOperations> currentTowerOperation = new GuiKept<>(StandardTowerOperations.STOP);
    private GuiKept<String> currentAirplane = new GuiKept<>("-");

    private Id id = new Id(IdPrefixes.TWR, IdAuthors.TWR, 0);

    private GUISlider slider;
    private Actuator actuator;
    private final SimulationStatistics statistics;


    public Tower(InfrastructureManager infrastructureManager, ClockV2 sleepClock, MaskManager<Mask> maskMaskManager, GUISliderManager sliders, ActuatorManager actuators, SimulationStatistics statistics) {

        GeneralFile o = FileManager.getGeneralFile();
        TowerOptions tOpts = o.getTowerOptions();

        this.name = tOpts.getName();
        int operationTime = tOpts.getTimeOfOperation();

        this.sleepClock = sleepClock;
        this.infrastructureManager = infrastructureManager;
        this.statistics = statistics;

        int min = operationTime - RANGE;
        if (min <= 0) min = 1;


        gates.addAll(infrastructureManager.getGates());
        runways.addAll(infrastructureManager.getRunways());

        slider = new GUISlider(name + " TIMES OF OP", name, min, operationTime+RANGE, operationTime, sliders);
        actuator = new Actuator(name, name, true, actuators);

        maskMaskManager.add(new TowerMask(name, id, currentTowerOperation, currentAirplane, new GuiKept<>(runways.size()), new GuiKept<>(gates.size()), slider, actuator));

    }

    public void waitOp(StandardTowerOperations op, Airplane airplane) {
        currentAirplane.set(airplane.getId().toString());
        currentTowerOperation.set(op);
        sleepClock.sleepTicks(slider.getValue());
    }


    public void endOfOp(){
        currentAirplane.set("-");
        currentTowerOperation.set(StandardTowerOperations.STOP);
    }

    public InfrastructureManager getInfrastructureManager() {
        return infrastructureManager;
    }




    public Id requestLanding(Airplane airplane) throws Exception {
        //PhaseChecker.planeAllowedState(airplane.getId() ,airplane.getAirplaneState(), new StandardAirplaneStates[]{StandardAirplaneStates.APPROACHING, StandardAirplaneStates.JUST_SPAWNED});
        //airplane.setAirplaneState(StandardAirplaneStates.WAITING_LANDING);

        waitOp(StandardTowerOperations.APPROVING_LANDING, airplane);

        int waitStart = sleepClock.getTime();
        long wallStart = System.nanoTime();
        Runway runway = runways.waitAndTake();
        statistics.resourceWaited(SimulationStatistics.Resource.RUNWAY, sleepClock.getTime() - waitStart, System.nanoTime() - wallStart);
        runway.assignToPlane(airplane.getId().toString());
        //airplane.setAirplaneState(StandardAirplaneStates.LANDING.toString() + " ON RWY " + runway.getName());

        endOfOp();
        return runway.getId();
    }





    public  void exitFromRunway(Airplane airplane, Id runwayId) throws  Exception{
        //PhaseChecker.planeAllowedState(airplane.getId() ,airplane.getAirplaneState(), new StandardAirplaneStates[]{StandardAirplaneStates.LANDING});

        waitOp(StandardTowerOperations.REVOKING_RUNWAY, airplane);

        Runway runway = infrastructureManager.findRunwayById(runwayId);
        runway.revoke();
        runways.add(runway);
        //airplane.setAirplaneState(StandardAirplaneStates.LANDED);
        endOfOp();
    }

    public Id requestGate(Airplane airplane) throws Exception {
        //PhaseChecker.planeAllowedState(airplane.getId() ,airplane.getAirplaneState(), new StandardAirplaneStates[]{StandardAirplaneStates.LANDED});
        //airplane.setAirplaneState(StandardAirplaneStates.WAITING_GATE);

        waitOp(StandardTowerOperations.ASSIGNING_GATE, airplane);

        int waitStart = sleepClock.getTime();
        long wallStart = System.nanoTime();
        Gate gate = gates.waitAndTake();
        statistics.resourceWaited(SimulationStatistics.Resource.GATE, sleepClock.getTime() - waitStart, System.nanoTime() - wallStart);
        gate.assignToPlane(airplane.getId().toString());
        //airplane.setAirplaneState(StandardAirplaneStates.AT_GATE.toString() + " " + gate.getName());

        endOfOp();
        return gate.getId();
    }

    public void exitFromGate(Airplane airplane, Id gateId) throws  Exception{
        //PhaseChecker.planeAllowedState(airplane.getId() ,airplane.getAirplaneState(), new StandardAirplaneStates[]{StandardAirplaneStates.AT_GATE});

        waitOp(StandardTowerOperations.REVOKING_GATE, airplane);

        Gate gate = infrastructureManager.findGateById(gateId);
        gate.revoke();
        gates.add(gate);
        //airplane.setAirplaneState(StandardAirplaneStates.TAXIING);
        endOfOp();
    }

    public Id requestTakeoff(Airplane airplane) throws Exception{
        //PhaseChecker.planeAllowedState(airplane.getId() ,airplane.getAirplaneState(), new StandardAirplaneStates[]{StandardAirplaneStates.TAXIING});
        //airplane.setAirplaneState(StandardAirplaneStates.WAITING_TAKEOFF);

        waitOp(StandardTowerOperations.APPROVING_TAKEOFF, airplane);

        int waitStart = sleepClock.getTime();
        long wallStart = System.nanoTime();
        Runway runway = runways.waitAndTake();
        statistics.resourceWaited(SimulationStatistics.Resource.RUNWAY, sleepClock.getTime() - waitStart, System.nanoTime() - wallStart);
        runway.assignToPlane(airplane.getId().toString());
        //airplane.setAirplaneState(StandardAirplaneStates.TAKING_OFF + " ON RWY " + runway.getName());

        endOfOp();
        return runway.getId();
    }

    public void declareAirborne(Airplane airplane, Id runwayId) throws Exception {
        //PhaseChecker.planeAllowedState(airplane.getId() ,airplane.getAirplaneState(), new StandardAirplaneStates[]{StandardAirplaneStates.TAKING_OFF});

        waitOp(StandardTowerOperations.REVOKING_RUNWAY, airplane);

        Runway runway = infrastructureManager.findRunwayById(runwayId);
        runway.revoke();
        runways.add(runway);
        //airplane.setAirplaneState(StandardAirplaneStates.DEPARTING);
        endOfOp();
    }





}
