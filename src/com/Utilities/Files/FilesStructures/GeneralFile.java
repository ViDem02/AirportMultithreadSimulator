package com.Utilities.Files.FilesStructures;

public class GeneralFile {
    private PassengerOption[] passengerOptions;
    private GateOption[] gateOptions;
    private RunwayOption[] runwayOptions;
    private FlightScheduleOption[] flightScheduleOptions;
    private TowerOptions towerOptions;

    public PassengerOption[] getPassengerOptions() {
        return passengerOptions;
    }

    public void setPassengerOptions(PassengerOption[] passengerOptions) {
        this.passengerOptions = passengerOptions;
    }

    public GateOption[] getGateOptions() {
        return gateOptions;
    }

    public void setGateOptions(GateOption[] gateOptions) {
        this.gateOptions = gateOptions;
    }

    public RunwayOption[] getRunwayOptions() {
        return runwayOptions;
    }

    public void setRunwayOptions(RunwayOption[] runwayOptions) {
        this.runwayOptions = runwayOptions;
    }

    public FlightScheduleOption[] getFlightScheduleOptions() {
        return flightScheduleOptions;
    }

    public void setFlightScheduleOptions(FlightScheduleOption[] flightScheduleOptions) {
        this.flightScheduleOptions = flightScheduleOptions;
    }

    public TowerOptions getTowerOptions() {
        return towerOptions;
    }
}
