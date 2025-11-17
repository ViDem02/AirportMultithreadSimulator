package com.Utilities.Clock.OLD;

import com.GUI.TechnicalComponents.Control;
import com.GUI.TechnicalComponents.ControlManager;
import com.GUI.TechnicalComponents.Regulator;
import com.GUI.TechnicalComponents.RegulatorsManager;
import com.GUI.UI.Actuators.Actuator;
import com.GUI.UI.GuiSliders.GUISlider;

import java.util.ArrayList;

public class ClockTimerV1 implements Runnable{

    private ArrayList<ClockV1> clockV1s = new ArrayList<>();
    private boolean hasStarted = false;
    private String name;

    Regulator clockTick;
    Control control;

    private GUISlider slider;
    private Actuator actuator;

    public ClockTimerV1(RegulatorsManager regulatorsManager, ControlManager controlManager, String name) {
        this.name = name;

        try {
            this.clockTick = new Regulator("MILLS BTWN TICKS OF [" + name + "]", name, 1, 2500, 1000, regulatorsManager);
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.control = new Control("START [" + name + "]", name, false, controlManager);
    }

    public void addClock(ClockV1 clockV1){
        if (!hasStarted) {
            clockV1s.add(clockV1);
        }else{
            System.out.println("The clock timer has already started and clock " + clockV1.getName() + " cannot be added");
        }
    }

    @Override
    public void run() {
        hasStarted = true;
        while(true){
            int delay = clockTick.getValue();
            if (delay > 0){
                try {
                    Thread.sleep(delay);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                if (control.isValue()){
                    for (ClockV1 clockV1 : clockV1s){
                        clockV1.ExecuteTick();
                    }
                }
            }

        }
    }
}
