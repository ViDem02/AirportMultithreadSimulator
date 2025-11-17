package com.GUI.TEST;

import com.GUI.TechnicalComponents.Control;
import com.GUI.TechnicalComponents.ControlManager;
import com.GUI.TechnicalComponents.Regulator;
import com.GUI.TechnicalComponents.RegulatorsManager;

import java.util.ArrayList;

public class ClockTimerGUI implements Runnable{

    private ArrayList<ClockGUI> clocks = new ArrayList<>();
    private boolean hasStarted = false;
    private String name;

    Regulator clockTick;
    Control control;

    public ClockTimerGUI(RegulatorsManager regulatorsManager, ControlManager controlManager, String name) {
        this.name = name;

        try {
            this.clockTick = new Regulator("Clock tick", "Clock Timer", 1, 2500, 2500, regulatorsManager);
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.control = new Control("Clock control", "Clock Timer", false, controlManager);


    }

    public void addClock(ClockGUI clock){
        if (!hasStarted) {
            clocks.add(clock);
        }else{
            System.out.println("The clock timer has already started and clock " + clock.getName() + " cannot be added");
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
                    for (ClockGUI clock : clocks){
                        clock.ExecuteTick();
                    }
                }
            }

        }
    }
}