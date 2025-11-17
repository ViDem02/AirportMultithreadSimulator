package com.Airport.Infrastructure.Structures.Runway;

import com.GUI.SharedVariables.GuiKept;
import com.GUI.TechnicalComponents.Regulator;
import com.GUI.UI.Actuators.Actuator;
import com.GUI.UI.Actuators.ActuatorManager;
import com.GUI.UI.GuiSliders.GUISlider;
import com.GUI.UI.GuiSliders.GUISliderManager;
import com.GUI.UI.Masks.Mask;
import com.GUI.UI.Masks.MaskManager;
import com.GUI.UI.Masks.RunwayMask;
import com.Utilities.Clock.V2.ClockV2;
import com.Utilities.IDs.Id;
import com.Utilities.Semaphore.NonStandardBooleanSemaphore;

public class Runway implements Runnable{
    private final String NOBODY = "nobody";
    private final int REG_RANGE = 10;

    private GuiKept<String> currentUser = new GuiKept<>(NOBODY);
    private String name;
    private GuiKept<RunwayOperations> currentOperation= new GuiKept<>(RunwayOperations.STOP);
    private Id id;

    private NonStandardBooleanSemaphore operationToDo = new NonStandardBooleanSemaphore(false);
    private NonStandardBooleanSemaphore operationCompleted = new NonStandardBooleanSemaphore(false);

    private boolean assigned;

    private ClockV2 sleepClock;

    private int allowedOperations = 0;

    private GUISlider slider;
    private Actuator actuator;


    public String getName() {
        return name;
    }

    public Runway(String name, int operationsTime, Id id, ClockV2 sleepClock, MaskManager<Mask> maskMaskManage, GUISliderManager sliders, ActuatorManager actuators){

        this.id = id;
        this.name = name;
        this.sleepClock = sleepClock;

        int minNumb = operationsTime-REG_RANGE;
        if (minNumb <0) minNumb = 1;


        slider = new GUISlider(name + " TIMES OF OP", name, minNumb, operationsTime+REG_RANGE, operationsTime, sliders);
        actuator = new Actuator(name, name, true, actuators);


        maskMaskManage.add(new RunwayMask(name, id, currentOperation, currentUser, slider, actuator));

        Thread thread = new Thread(this);
        thread.start();
    }

    @Override
    public void run() {
        while(true){
            actuator.waitTrue();
            System.out.println("A1");
            operationToDo.waitState(true);
            System.out.println("A2");
            sleepClock.sleepTicks(slider.getValue());
            System.out.println("A3");
            operationToDo.setState(false);
            System.out.println("A4");
            operationCompleted.setState(true);
            System.out.println("A5");
            currentOperation.set(RunwayOperations.STOP);
            System.out.println("A6");
        }
    }

    public void assignToPlane(String airplaneName) throws Exception {
        if (!this.assigned){
            this.currentUser.set(airplaneName);
            assigned = true;
        }else{
            throw new Exception("Runway " + name + " already assigned!");
        }
    }

    public void revoke() throws Exception {
        if (assigned){
            this.assigned = false;
            this.currentUser.set(NOBODY);
        }else{
            throw new Exception("Runway " + name  + " not assigned!");
        }
    }

    public String getCurrentUser() {
        return currentUser.get();
    }


    public void checkOperations() throws Exception {
        if (allowedOperations == 0) throw new Exception("This element must be accessed via infrastructureManager: " + id.toString());
        allowedOperations--;
    }
    public void takeOff() throws  Exception{
        checkOperations();
        operationCompleted.setState(false);
        operationToDo.waitState(false);
        operationToDo.setState(true);
        currentOperation.set(RunwayOperations.TAKE_OFF);
        operationCompleted.waitState(true);
    }


    public void land() throws Exception {
        checkOperations();
        operationCompleted.setState(false);
        operationToDo.waitState(false);
        operationToDo.setState(true);
        currentOperation.set(RunwayOperations.LAND);
        operationCompleted.waitState(true);
    }


    public Id getId() {
        return this.id;
    }

    public boolean isAssigned() {
        return this.assigned;
    }

    @Override
    public String toString() {
        return "Runway{" +
                "name='" + name + '\'' +
                ", regulatorValue=" + slider.getValue() +
                ", id=" + id +
                '}';
    }

    public int getAllowedOperations() {
        return allowedOperations;
    }

    public void setAllowedOperations(int allowedOperations) {
        this.allowedOperations = allowedOperations;
    }
}

