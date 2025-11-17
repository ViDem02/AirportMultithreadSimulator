package com.Airport.Infrastructure.Structures.Terminal;

import com.Passengers.PassengerManager;
import com.Passengers.StandardLocations;
import com.Utilities.Containers.PassengerContainer;

public class Terminal extends PassengerContainer {


    public Terminal(PassengerManager passengerManager) {
        super(StandardLocations.TERMINAL);
        PassengerContainer passengers = passengerManager.takePassengersByLocation(StandardLocations.TERMINAL.toString());
        super.transfer(passengers);
    }


    public PassengerContainer takePassengersByDestination(StandardLocations destination){
        PassengerContainer container = new PassengerContainer(StandardLocations.TRML_TRANSFER);
        for (int i = 0; i < this.size(); i++){
            if (this.get(i).getDestination() == destination) {
                container.add(this.take(i));
                i--;
            };
        }
        return container;
    }



}
