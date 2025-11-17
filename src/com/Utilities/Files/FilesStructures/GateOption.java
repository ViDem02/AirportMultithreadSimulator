package com.Utilities.Files.FilesStructures;

public class GateOption {
    private String name;
    private int timeForOperation;
    private int maxPassengers;

    public int getMaxPassengers() {
        return maxPassengers;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getTimeForOperation() {
        return timeForOperation;
    }

    public void setTimeForOperation(int timeForOperation) {
        this.timeForOperation = timeForOperation;
    }

}
