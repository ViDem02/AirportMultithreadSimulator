package com.Utilities.Containers;

import com.GUI.TechnicalComponents.StatusKeeper;
import com.GUI.TechnicalComponents.StatusKeeperManager;
import com.GUI.StatusKeeperTypes;

import com.GUI.UI.VisualContainerMonitor.VisualContainerMonitor;
import com.Passengers.Passenger;
import com.Passengers.StandardLocations;
import com.Utilities.IDs.Id;

import java.util.ArrayList;

public class PassengerContainer extends ArrayList<Passenger> {
    private String locationName;
    private StatusKeeper statusKeeper;
    private VisualContainerMonitor visualContainerMonitor = null;


    public PassengerContainer(StandardLocations stdLoc) {
        this.locationName = "[STD] " + stdLoc;

    }

    public PassengerContainer(String locationName){

        this.locationName = locationName;
    }

    public void addVisualContainerMonitor(VisualContainerMonitor visualContainerMonitor){
        this.visualContainerMonitor = visualContainerMonitor;
        visualContainerMonitor.update();
    }

    public void addStatusKeeper(StatusKeeperManager statusKeeperManager){
        statusKeeper = new StatusKeeper(locationName + " container", "PassengerCont", "0", StatusKeeperTypes.PASSENGER_CONTAINER, statusKeeperManager);
    }

    @Override
    public boolean add(Passenger passenger){
        for (Passenger p : this){
            if (p.getId() == passenger.getId()){
                System.out.println("WARING! there's another passenger name = " + p.getName() + " with id = " + p.getId());
            }
        }
        passenger.setLocation(locationName.toString());
        if (statusKeeper != null) statusKeeper.setValue(String.valueOf(this.size()));
        if (visualContainerMonitor != null) visualContainerMonitor.update();
        return super.add(passenger);
    }


    public boolean addAll(ArrayList<Passenger> newPass){
        if (statusKeeper != null) statusKeeper.setValue(String.valueOf(this.size()));
        for(Passenger p : newPass) add(p);
        return true;
    }


    public void transfer(PassengerContainer passengers) {
        for (int i = 0; i < passengers.size(); i++) {
            Passenger p = passengers.take(i);
            i--;
            this.add(p);
        }
        if (statusKeeper != null) statusKeeper.setValue(String.valueOf(this.size()));
        if (visualContainerMonitor != null) visualContainerMonitor.update();
    }


    
    public Passenger take(int index){
        Passenger p = super.get(index);
        super.remove(index);
        //p.setLocation("UNKWN_EXITED_FROM:" + this.locationName);
        if (statusKeeper != null) statusKeeper.setValue(String.valueOf(this.size()));
        if (visualContainerMonitor != null) visualContainerMonitor.update();
        return p;
    }



    public Passenger takeById(Id id){
        for (int i = 0; i < this.size(); i++){
            if (this.take(i).getId().toString().equals(id.toString())) return take(i);
        }
        if (statusKeeper != null) statusKeeper.setValue(String.valueOf(this.size()));
        if (visualContainerMonitor != null) visualContainerMonitor.update();
        return null;
    }

    public ArrayList<Passenger> takeByName (String s){
        ArrayList<Passenger> passengers = new ArrayList<>();
        for (int i = 0; i < this.size(); i++){
            if (this.take(i).getName().equals(s)) passengers.add(take(i));
        }
        if (statusKeeper != null)  statusKeeper.setValue(String.valueOf(this.size()));
        if (visualContainerMonitor != null) visualContainerMonitor.update();
        return passengers;
    }

    public ArrayList<Passenger> takeAll(String reason){
        System.out.println("TAKE REASON = " + reason);
        if (this.size() == 0) return new ArrayList<>();
        ArrayList<Passenger> result = new ArrayList<>();
        int i = this.size()-1;
        while(this.size() > 0){
            result.add(this.take(i));
            i--;
        }
        if (visualContainerMonitor != null) visualContainerMonitor.update();
        return result;
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder("PassengerContainer{");
        for (Passenger p : this){
            result.append("\n" + "\t").append(p.toString());
        }
        result.append("\n}");

        if (visualContainerMonitor != null) visualContainerMonitor.update();
        return result.toString();
    }
}
