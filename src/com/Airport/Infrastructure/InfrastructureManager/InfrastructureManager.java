package com.Airport.Infrastructure.InfrastructureManager;

import com.Airport.Infrastructure.Structures.Gate.Gate;
import com.Airport.Infrastructure.Structures.Runway.Runway;
import com.Airport.Infrastructure.Structures.Terminal.Terminal;
import com.GUI.UI.Actuators.ActuatorManager;
import com.GUI.UI.GuiSliders.GUISliderManager;
import com.GUI.UI.Masks.Mask;
import com.GUI.UI.Masks.MaskManager;
import com.Passengers.PassengerManager;
import com.Utilities.Clock.V2.ClockV2;
import com.Utilities.Files.FileManager;
import com.Utilities.Files.FilesStructures.GateOption;
import com.Utilities.Files.FilesStructures.GeneralFile;
import com.Utilities.Files.FilesStructures.RunwayOption;
import com.Utilities.IDs.Id;
import com.Utilities.IDs.IdAuthors;
import com.Utilities.IDs.IdPrefixes;

import java.util.ArrayList;

public class InfrastructureManager {

    ArrayList<Gate> gates = new ArrayList<>();
    ArrayList<Runway> runways = new ArrayList<>();


    int gateIndex = 0;
    int runwaysIndex = 0;

    private Id generateGateId(){
        gateIndex += 1;
        return new Id(IdPrefixes.GATE, IdAuthors.INFR_MGR, gateIndex);
    }

    private Id generateRunwayId(){
        runwaysIndex += 1;
        return new Id(IdPrefixes.RNW, IdAuthors.INFR_MGR, runwaysIndex);
    }


    public InfrastructureManager(ClockV2 sleepClock, Terminal terminal, PassengerManager passengerManager, MaskManager<Mask> maskMaskManager, GUISliderManager sliders, ActuatorManager actuators) {


        GeneralFile o = FileManager.getGeneralFile();
        GateOption[] gOpts = o.getGateOptions();

        for (GateOption gOpt : gOpts){
            gates.add(new Gate(
                    gOpt.getName(),
                    passengerManager,
                    gOpt.getTimeForOperation(),
                    sliders,
                    actuators,
                    terminal,
                    sleepClock,
                    generateGateId(),
                    maskMaskManager,
                    gOpt.getMaxPassengers()
            ));
        }

        RunwayOption[] rOpts = o.getRunwayOptions();

        for (RunwayOption rOpt : rOpts){
            runways.add(new Runway(
                    rOpt.getName(),
                    rOpt.getTimeForOperation(),
                    generateRunwayId(),
                    sleepClock,
                    maskMaskManager,
                    sliders,
                    actuators
            ));
        }

    }

    public Gate findGateById(Id gateId) throws Exception {
        Gate gate = null;
        for (Gate g : gates){
            if (g.getId() == gateId) gate = g;
        }
        if (gate == null) throw new Exception("There's no gate with this id = " + gateId);
        return gate;
    }

    public Runway findRunwayById(Id runwayId) throws Exception {
        Runway runway = null;
        for (Runway r : runways){
            if (r.getId() == runwayId) runway = r;
        }
        if (runway == null) throw new Exception("There's no gate with this id = " + runwayId);
        return runway;
    }
    
    public Id assignGate(Id gateId, Id planeId) throws Exception {
        Gate gate = findGateById(gateId);
        if (!gate.isAssigned()) throw new Exception("The gate " + gate.getId() + " is alreay assigned!");
        gate.assignToPlane(planeId.toString());
        return gate.getId();
    }
    
    
    public void revokeGate(Id gateId) throws Exception{
        Gate gate = findGateById(gateId);
        if (!gate.isAssigned()) throw new Exception("The gate " + gate.getId() + " is not assigned!");
        gate.revoke();
    }

    public Id assignRunway(Id runwayId, Id planeId) throws  Exception{
        Runway runway = findRunwayById(runwayId);
        if (runway.isAssigned()) throw new Exception("The runway " + runway.getId() + " is already assigned");
        runway.assignToPlane(planeId.toString());
        return runway.getId();
    }

    public void revokeRunway(Id runwayId) throws Exception {
        Runway runway = findRunwayById(runwayId);
        if (!runway.isAssigned()) throw new Exception("The runway" + runwayId + " is not assigned!");
        runway.revoke();
    }

    public Gate accessGate(Id planeId, Id gateId) throws Exception {
        Gate gate = findGateById(gateId);
        gate.setAllowedOperations(1);
        if (!gate.getCurrentUser().equals(planeId.toString())) throw  new Exception(gateId + " is not assigned to " + planeId);
        return gate;
    }

    public Runway accessRunway(Id planeId, Id runwayId) throws Exception {
        Runway runway = findRunwayById(runwayId);
        runway.setAllowedOperations(1);
        if (!runway.getCurrentUser().equals(planeId.toString())) throw  new Exception(runwayId + " is not assigned to " + planeId);
        return runway;
    }

    public ArrayList<Gate> getGates() {
        return gates;
    }

    public ArrayList<Runway> getRunways() {
        return runways;
    }

    @Override
    public String toString() {
        return "InfrastructureManager{" +
                "gates=" + gates +
                ", runways=" + runways +
                ", gateIndex=" + gateIndex +
                ", runwaysIndex=" + runwaysIndex +
                '}';
    }
}
