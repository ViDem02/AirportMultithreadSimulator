package com.Utilities.CheckPhase;

import com.Airport.Airplanes.Airplane.StandardAirplaneStates;
import com.Utilities.IDs.Id;

import java.util.ArrayList;

public class PhaseChecker {
    @Deprecated
    public static void planeAllowedState(Id planeId, StandardAirplaneStates currentPhase, StandardAirplaneStates[] allowedPhases) throws Exception{
        for (StandardAirplaneStates state : allowedPhases){
            if (state == currentPhase) return;
        }
        ArrayList<StandardAirplaneStates> states = new ArrayList<>();
        for (StandardAirplaneStates s : allowedPhases)
            states.add(s);
        throw new Exception("The plane " + planeId + "is in state " + currentPhase + " and should be in states: " + states);
    }

}
