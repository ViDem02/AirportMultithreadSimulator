package com.Utilities.Files.FilesStructures;

public class FlightScheduleOption {
    private String airplaneName;
    private String origin;
    private String destination;
    private int maxPassengers;
    private int timesOfOperation;
    private AirplanePassengerOption[] airplanePassengerOptions;
    private int spawnTime;

    public String getAirplaneName() {
        return airplaneName;
    }

    public void setAirplaneName(String airplaneName) {
        this.airplaneName = airplaneName;
    }

    public String getOrigin() {
        return origin;
    }

    public void setOrigin(String origin) {
        this.origin = origin;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public AirplanePassengerOption[] getAirplanePassengerOptions() {
        return airplanePassengerOptions;
    }

    public void setAirplanePassengerOptions(AirplanePassengerOption[] airplanePassengerOptions) {
        this.airplanePassengerOptions = airplanePassengerOptions;
    }

    public int getMaxPassengers() {
        return maxPassengers;
    }

    public void setMaxPassengers(int maxPassengers) {
        this.maxPassengers = maxPassengers;
    }

    public int getTimesOfOperation() {
        return timesOfOperation;
    }

    public int getSpawnTime() {
        return spawnTime;
    }
}
