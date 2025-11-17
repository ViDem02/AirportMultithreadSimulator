package com.GUI.UI.Actuators;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import java.awt.*;
import java.util.ArrayList;

public class ActuatorSpawnButton extends JButton {

    Actuator actuator;

    public void updateColor(){
        boolean selected = actuator.isValue();
        this.setOpaque(true);
        if (selected){
            this.setBackground(new Color(3, 252, 23));
        }else{
            this.setBackground(new Color(252, 25, 48));
        }
    }


    public ActuatorSpawnButton(Actuator actuator) {
        super("SPAWN");
        this.actuator = actuator;
        actuator.addActuatorSpawnButton(this);
        this.updateColor();
        this.addActionListener(e -> {
            actuator.spawnInOwnFrame();
        });
    }


}
