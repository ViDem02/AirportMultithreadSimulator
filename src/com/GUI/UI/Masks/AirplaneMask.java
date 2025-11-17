package com.GUI.UI.Masks;

import com.GUI.SharedVariables.GuiKept;
import com.GUI.UI.Actuators.Actuator;
import com.GUI.UI.GuiSliders.GUISlider;
import com.GUI.UI.VisualContainerMonitor.VisualContainerMonitor;
import com.Passengers.StandardLocations;
import com.Utilities.IDs.Id;

import javax.swing.*;

import static com.GUI.UI.Fields.ConfigField.createConfigField;
import static com.GUI.UI.Fields.ContainerMonitorField.createMonitorField;
import static com.GUI.UI.Fields.DataField.createDataField;
import static com.GUI.UI.Fields.Title.createTitle;

public class AirplaneMask extends Mask{


    GuiKept<StandardLocations> origin;
    GuiKept<StandardLocations> destination;
    GuiKept<Integer> spawnTime;
    GuiKept<String> airplaneState;
    VisualContainerMonitor monitor;
    GUISlider slider;
    Actuator actuator;

    public AirplaneMask(String name, Id id, GuiKept<StandardLocations> origin, GuiKept<StandardLocations> destination, GuiKept<Integer> spawnTime, GuiKept<String> airplaneState, VisualContainerMonitor monitor, GUISlider slider, Actuator actuator) {
        super(name, id);
        this.origin = origin;
        this.destination = destination;
        this.spawnTime = spawnTime;
        this.airplaneState = airplaneState;
        this.monitor = monitor;
        this.slider = slider;
        this.actuator = actuator;
    }

    @Override
    public JPanel getGuiMask() {
        JPanel p1 = new JPanel();
        p1.setLayout(new BoxLayout(p1, BoxLayout.Y_AXIS));
        p1.add(createTitle("AIRPLANE"));
        p1.add(createDataField(origin, "Origin"));
        p1.add(createDataField(destination, "Destination"));
        p1.add(createDataField(spawnTime, "SpawnTime"));
        p1.add(createDataField(airplaneState, "AirplaneState"));
        p1.add(createMonitorField(monitor, "Passengers inside"));
        p1.add(createConfigField(slider, actuator));
        return p1;
    }
}
