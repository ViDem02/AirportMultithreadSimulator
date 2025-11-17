package com.GUI.UI.Fields;

import com.GUI.UI.Actuators.Actuator;
import com.GUI.UI.Actuators.ActuatorManager;
import com.GUI.UI.Actuators.ActuatorSpawnButton;
import com.GUI.UI.GuiSliders.GUISlider;
import com.GUI.UI.GuiSliders.GUISliderManager;

import javax.swing.*;
import java.awt.*;

public class ConfigField {

    public static final int minCol = 30;


    public static JPanel createConfigField(GUISlider slider, Actuator actuator){
        JPanel panel = new JPanel();
        JLabel titleLabel = new JLabel("CONFIG: ");
        titleLabel.setFont(new Font(titleLabel.getFont().getName(), Font.BOLD, titleLabel.getFont().getSize()+2));
        panel.add(titleLabel);
        panel.add(slider.getSpawnSwitch());
        panel.add(new ActuatorSpawnButton(actuator));
        return panel;
    }

    public static void main(String[] args) {
        JFrame f = new JFrame("Text Field Examples");
        JFrame.setDefaultLookAndFeelDecorated(true);
        f.getContentPane().setLayout(new FlowLayout());
        JPanel p = new JPanel(new GridLayout(2, 1));

        GUISliderManager guiSliders = new GUISliderManager();
        ActuatorManager actuators = new ActuatorManager();



        f.add(createConfigField(new GUISlider("S_1", "auth", 1, 10, 5, guiSliders), new Actuator("A_1", "A!", false, actuators)));

        f.getContentPane().add(p);
        f.pack();
        f.setVisible(true);

    }

}
