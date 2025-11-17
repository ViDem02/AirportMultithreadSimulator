package com.GUI.UI.Masks;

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

public class TowerMask extends Mask{


    GuiKept<StandardTowerOperations> currentOperation;
    GuiKept<String> currentAirplane;
    GuiKept<Integer> qtaRunways;
    GuiKept<Integer> qtaGates;
    GUISlider slider;
    Actuator actuator;


    public TowerMask(String name, Id id, GuiKept<StandardTowerOperations> currentOperation, GuiKept<String> currentAirplane, GuiKept<Integer> qtaRunways, GuiKept<Integer> qtaGates, GUISlider slider, Actuator actuator) {
        super(name, id);
        this.currentOperation = currentOperation;
        this.currentAirplane = currentAirplane;
        this.qtaRunways = qtaRunways;
        this.qtaGates = qtaGates;
        this.slider = slider;
        this.actuator = actuator;
    }

    @Override
    public JPanel getGuiMask() {
        JPanel p1 = new JPanel();
        p1.add(createTitle("TOWER"));
        p1.setLayout(new BoxLayout(p1, BoxLayout.Y_AXIS));
        p1.add(createDataField(currentOperation, "Current Operation"));
        p1.add(createDataField(currentAirplane, "Current Plane"));
        p1.add(createDataField(qtaGates, "Gates quantity"));
        p1.add(createDataField(qtaRunways, "Runways quantity"));
        p1.add(createConfigField(slider, actuator));
        return p1;
    }
}
