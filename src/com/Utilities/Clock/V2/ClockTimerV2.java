package com.Utilities.Clock.V2;

import com.GUI.TechnicalComponents.Control;
import com.GUI.TechnicalComponents.ControlManager;
import com.GUI.TechnicalComponents.Regulator;
import com.GUI.TechnicalComponents.RegulatorsManager;
import com.GUI.UI.Actuators.Actuator;
import com.GUI.UI.Actuators.ActuatorManager;
import com.GUI.UI.GuiSliders.GUISlider;
import com.GUI.UI.GuiSliders.GUISliderManager;
import com.Utilities.Clock.V2.ClockV2;

import java.util.ArrayList;

public class ClockTimerV2 implements Runnable{

    private ArrayList<ClockV2> clockV2s = new ArrayList<>();
    private boolean hasStarted = false;
    private String name;

    
    private GUISlider slider;
    private Actuator actuator;

    private final int MIN = 1;
    private final int MAX = 2500;
    private final int VALUE = 1000;

    public ClockTimerV2(String name, ActuatorManager actuators, GUISliderManager guiSliders) {
        this.name = name;

        this.slider = new GUISlider("MILLS BTWN TICKS OF [" + name + "]", name, MIN, MAX, VALUE, guiSliders);
        this.actuator = new Actuator(name + " FUNCTION", name, false, actuators);
        Thread t = new Thread(this);
        t.start();
    }

    public void addClock(ClockV2 clockV2){
        clockV2s.add(clockV2);
        clockV2.addSliderAndActuator(actuator, slider);
    }

    public void setEnabled(boolean enabled) {
        actuator.updateAll(enabled);
    }

    public void setTickDelay(int milliseconds) {
        if (milliseconds <= 0) {
            throw new IllegalArgumentException("Tick delay must be positive");
        }
        slider.setValue(milliseconds);
    }

    @Override
    public void run() {
        hasStarted = true;
        while(true){
            int delay = slider.getValue();
            if (delay > 0){
                try {
                    Thread.sleep(delay);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                if (actuator.isValue()){
                    for (ClockV2 clockV2 : clockV2s){
                        clockV2.ExecuteTick();
                    }
                }
            }

        }
    }
}