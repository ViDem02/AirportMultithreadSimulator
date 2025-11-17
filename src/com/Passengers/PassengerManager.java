package com.Passengers;

import com.GUI.TechnicalComponents.StatusKeeperManager;
import com.GUI.UI.Masks.Mask;
import com.GUI.UI.Masks.MaskManager;
import com.Utilities.Containers.PassengerContainer;
import com.Utilities.Files.FileManager;
import com.Utilities.Files.FilesStructures.GeneralFile;
import com.Utilities.Files.FilesStructures.PassengerOption;
import com.Utilities.IDs.Id;
import com.Utilities.IDs.IdAuthors;
import com.Utilities.IDs.IdPrefixes;

import java.util.ArrayList;

public class PassengerManager {

    ArrayList<Passenger> passCont = new ArrayList<>();

    private int passengerIndex = 0;

    private Id generatePassengerId(){
        passengerIndex += 1;
        return new Id(IdPrefixes.PSGR, IdAuthors.PASS_MGR, passengerIndex);
    }

    public PassengerManager(MaskManager<Mask> maskMaskManager) {

        GeneralFile o = FileManager.getGeneralFile();
        PassengerOption[] pOpts = o.getPassengerOptions();

        for (PassengerOption pOpt : pOpts){
            for (int i = 0; i < pOpt.getQta(); i++){
                StandardLocations standardDest;
                try{
                    standardDest = StandardLocations.valueOf(pOpt.getDestination());
                }catch (IllegalArgumentException e){
                    standardDest = StandardLocations.JSON_NON_STANDARD_LOCATION;
                }

                Passenger p = new Passenger(
                        pOpt.getName(),
                        generatePassengerId(),
                        "PASSENGER_MGR",
                        standardDest,
                        maskMaskManager
                );
                p.setLocation(StandardLocations.TERMINAL.toString());
                passCont.add(p);
            }
        }
    }


    public PassengerContainer takePassengersByLocation(String location){
        PassengerContainer container = new PassengerContainer(StandardLocations.PASS_MGR_TRANSFER);
        for (int i = 0; i < passCont.size(); i++){
            String checkL = passCont.get(i).getLocation();
            if (passCont.get(i).getLocation().equals(location)) {
                container.add(passCont.remove(i));
                i--;
            };
        }
        return container;
    }



    @Override
    public String toString() {
        return "PassengerManager{" +
                "\npassCont=" + passCont.toString() +
                "\npassengerIndex=" + passengerIndex +
                '}';
    }
}
