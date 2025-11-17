package com.GUI.UI.Masks;

import com.Airport.Airplanes.Airplane.Airplane;
import com.Airport.Infrastructure.Structures.Runway.Runway;
import com.GUI.TechnicalComponents.StatusKeeper;
import com.Passengers.Passenger;

import java.util.ArrayList;

public class MaskManager<T> extends ArrayList<Mask>{

    @Override
    public boolean add(Mask mask) {
        int findings = 0;

        for (Mask m : this){
            if (m.getName().equals(mask.getName())) findings = findings + 1;
        }

        if (findings > 0) mask.setIndex(findings);

        super.add(mask);
        return true;
    }


    public MaskManager<TowerMask> createSpecificManager(MaskTypes type){
        MaskManager<TowerMask> result = new MaskManager<>();

        for (Mask m : this){
            switch (type){
                case TOWER:
                    if (m instanceof TowerMask) result.add(m);
                    break;
                case GATE:
                    if (m instanceof GateMask) result.add(m);
                    break;
                case RUNWAY:
                    if (m instanceof RunwayMask) result.add(m);
                    break;
                case AIRPLANE:
                    if (m instanceof AirplaneMask) result.add(m);
                    break;
                case PASSENGER:
                    if (m instanceof PassengerMask) result.add(m);
                    break;
                case TEST:
                    if (m instanceof TestMask) result.add(m);
                    break;
            }
        }
        return result;
    }


}
