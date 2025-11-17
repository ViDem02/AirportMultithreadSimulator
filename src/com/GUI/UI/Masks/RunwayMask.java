package com.GUI.UI.Masks;

import com.Airport.Infrastructure.Structures.Runway.Runway;
import com.Airport.Infrastructure.Structures.Runway.RunwayOperations;
import com.Airport.Tower.StandardTowerOperations;
import com.GUI.SharedVariables.GuiKept;
import com.GUI.UI.Actuators.Actuator;
import com.GUI.UI.GuiSliders.GUISlider;
import com.Utilities.IDs.Id;

import javax.swing.*;
import java.awt.*;

import static com.GUI.UI.Fields.ConfigField.createConfigField;
import static com.GUI.UI.Fields.DataField.createDataField;
import static com.GUI.UI.Fields.Title.createTitle;

public class RunwayMask extends Mask{


    GuiKept<RunwayOperations> currentOperation;
    GuiKept<String> currentAirplane;
    GUISlider slider;
    Actuator actuator;


    public RunwayMask(String name, Id id, GuiKept<RunwayOperations> currentOperation, GuiKept<String> currentAirplane, GUISlider slider, Actuator actuator) {
        super(name, id);
        this.currentOperation = currentOperation;
        this.currentAirplane = currentAirplane;
        this.slider = slider;
        this.actuator = actuator;
    }

    @Override
    public JPanel getGuiMask() {
        JPanel p1 = new JPanel();
        p1.add(createTitle("RUNWAY"));
        p1.setLayout(new BoxLayout(p1, BoxLayout.Y_AXIS));
        p1.add(createDataField(currentOperation, "Current Operation"));
        p1.add(createDataField(currentAirplane, "Current Plane"));
        p1.add(createConfigField(slider, actuator));
        return p1;
    }
}
