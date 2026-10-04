package com.Airport.Airplanes.AirplaneManager;

import com.Airport.Airplanes.Airplane.Airplane;
import com.Airport.Infrastructure.InfrastructureManager.InfrastructureManager;
import com.Airport.Tower.Tower;
import com.GUI.UI.Actuators.ActuatorManager;
import com.GUI.UI.GuiSliders.GUISliderManager;
import com.GUI.UI.Masks.Mask;
import com.GUI.UI.Masks.MaskManager;
import com.Passengers.Passenger;
import com.Passengers.StandardLocations;
import com.Utilities.Clock.OLD.ClockV1;
import com.Utilities.Clock.V2.ClockV2;
import com.Utilities.Containers.PassengerContainer;
import com.Utilities.Files.FileManager;
import com.Utilities.Files.FilesStructures.AirplanePassengerOption;
import com.Utilities.Files.FilesStructures.FlightScheduleOption;
import com.Utilities.IDs.Id;
import com.Utilities.IDs.IdAuthors;
import com.Utilities.IDs.IdPrefixes;
import com.Utilities.Statistics.SimulationStatistics;

import java.util.ArrayList;

public class AirplaneManager extends ArrayList<Airplane>{

    int airplanePassengerIndex = 0;
    int airplaneIndex = 0;
    MaskManager<Mask> maskMaskManager;
    private final SimulationStatistics statistics;

    public Id generateAirplanePassengerId(){
        airplanePassengerIndex++;
        return new Id(IdPrefixes.PSGR, IdAuthors.ARPL_MANAGER, airplanePassengerIndex);
    }

    public Id generatePlaneId(){
        airplaneIndex++;
        return new Id(IdPrefixes.AIR, IdAuthors.AIR_MGR, airplaneIndex);
    }

    public PassengerContainer getPlanePassegers(FlightScheduleOption fOpt){
        PassengerContainer result = new PassengerContainer(StandardLocations.ARPL_MANAGER);

        AirplanePassengerOption[] passengers =  fOpt.getAirplanePassengerOptions();
        for(AirplanePassengerOption pOpt : passengers){

            StandardLocations standardDest;
            try{
                standardDest = StandardLocations.valueOf(pOpt.getDestination());
            }catch (Exception e){
                standardDest = StandardLocations.JSON_NON_STANDARD_LOCATION;
            }

            for (int i = 0; i < pOpt.getQta(); i++){
                Passenger p = new Passenger(
                    pOpt.getName(),
                    generateAirplanePassengerId(),
                    "PASSENGER_MGR",
                    standardDest,
                    maskMaskManager
                );
                result.add(p);
            }
        }

        return result;
    }

    public AirplaneManager(ClockV2 clockV2, Tower tower, InfrastructureManager infrastructureManager, MaskManager<Mask> maskMaskManager, ActuatorManager actuators, GUISliderManager sliders, SimulationStatistics statistics) {

        FlightScheduleOption[] fOpts = FileManager.getGeneralFile().getFlightScheduleOptions();

        this.maskMaskManager = maskMaskManager;
        this.statistics = statistics;

        for (FlightScheduleOption fOpt : fOpts){


            StandardLocations standardOrigin;
            StandardLocations standardDest;
            try{
                standardOrigin = StandardLocations.valueOf(fOpt.getOrigin());
                standardDest = StandardLocations.valueOf(fOpt.getDestination());
            }catch (Exception e){
                standardOrigin = StandardLocations.JSON_NON_STANDARD_LOCATION;
                standardDest = StandardLocations.JSON_NON_STANDARD_LOCATION;
            }



            Airplane a = new Airplane(
                    fOpt.getAirplaneName(),
                    standardOrigin,
                    standardDest,
                    fOpt.getSpawnTime(),
                    fOpt.getMaxPassengers(),
                    getPlanePassegers(fOpt),
                    infrastructureManager,
                    fOpt.getTimesOfOperation(),
                    tower,
                    generatePlaneId(),
                    clockV2,
                    actuators,
                    sliders,
                    maskMaskManager,
                    statistics
            );

            this.add(a);

        }
    }

    public void startAll(){
        for (Airplane a : this){
            System.out.println("Set start to plane = "  + a);
            Thread thread = new Thread(a);
            thread.start();
        }
        Thread reportThread = new Thread(() -> {
            while (!statistics.isComplete()) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
            statistics.writeCsv("statistics.csv");
        }, "statistics-reporter");
        reportThread.setDaemon(true);
        reportThread.start();
    }

    public void waitForCompletion() throws InterruptedException {
        while (!statistics.isComplete()) {
            Thread.sleep(50);
        }
        statistics.writeCsv("statistics.csv");
    }
}
