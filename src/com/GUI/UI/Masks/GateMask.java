package com.GUI.UI.Masks;

import com.Airport.Infrastructure.Structures.Gate.GateOperations;
import com.GUI.SharedVariables.GuiKept;
import com.GUI.UI.Actuators.Actuator;
import com.GUI.UI.GuiSliders.GUISlider;
import com.GUI.UI.VisualContainerMonitor.VisualContainerMonitor;
import com.Passengers.StandardLocations;
import com.Utilities.IDs.Id;

import javax.swing.*;
import java.awt.*;

import static com.GUI.UI.Fields.ConfigField.createConfigField;
import static com.GUI.UI.Fields.ContainerMonitorField.createMonitorField;
import static com.GUI.UI.Fields.DataField.createDataField;
import static com.GUI.UI.Fields.Title.createTitle;

public class GateMask extends Mask{


    GuiKept<GateOperations> currentOperation;
    GuiKept<String> currentAirplane;
    VisualContainerMonitor monitor;
    GuiKept<StandardLocations> requestedDestination;
    GUISlider slider;
    Actuator actuator;


    public GateMask(String name, Id id, GuiKept<GateOperations> currentOperation, GuiKept<String> currentAirplane, VisualContainerMonitor monitor, GuiKept<StandardLocations> requestedDestination, GUISlider slider, Actuator actuator) {
        super(name, id);
        this.currentOperation = currentOperation;
        this.currentAirplane = currentAirplane;
        this.monitor = monitor;
        this.requestedDestination = requestedDestination;
        this.slider = slider;
        this.actuator = actuator;
    }

    @Override
    public JPanel getGuiMask() {
        JPanel p1 = new JPanel();
        p1.setLayout(new BoxLayout(p1, BoxLayout.Y_AXIS));
        p1.add(createTitle("GATE"));
        p1.add(createDataField(currentOperation, "Current Operation"));
        p1.add(createDataField(currentAirplane, "Current Plane"));
        p1.add(createDataField(requestedDestination, "Requested Destination"));
        p1.add(createMonitorField(monitor, "Passengers inside"));
        p1.add(createConfigField(slider, actuator));
        return p1;
    }
}
