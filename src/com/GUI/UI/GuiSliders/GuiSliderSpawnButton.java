package com.GUI.UI.GuiSliders;

import com.GUI.UI.Actuators.Actuator;
import javafx.scene.control.Slider;

import javax.swing.*;
import java.awt.*;

public class GuiSliderSpawnButton extends JPanel {




    public static JPanel generateGUI(GUISlider slider) {

        JPanel panel = new JPanel();
        JButton button = new JButton("SLIDER");
        JTextArea field = new JTextArea(1, 4);
        slider.getGUIKeptValue().addJTextAreas(field);
        field.setText(String.valueOf(slider.getValue()));

        panel.add(button);
        panel.add(field);

        button.addActionListener(e -> {
            slider.generateGUI();
        });
        return  panel;
    }


}
