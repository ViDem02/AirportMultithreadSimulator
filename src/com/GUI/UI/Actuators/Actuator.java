package com.GUI.UI.Actuators;

import com.GUI.TechnicalComponents.ControlManager;
import com.Utilities.Semaphore.NonStandardBooleanSemaphore;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

public class Actuator {

    private static final String BUTTON_TEXT = "CIAO";
    private String name;
    private String originalName;
    private String author;
    private boolean value;
    private int xCoord = 0;
    private int yCoord = 0;


    private ArrayList<CustomSwitch> checkBoxes = new ArrayList<>();
    private ArrayList<ActuatorSpawnButton> spawnButtons = new ArrayList<>();

    private NonStandardBooleanSemaphore semaphore = null;

    public void addSemaphore(NonStandardBooleanSemaphore semaphore){
        this.semaphore = semaphore;
    }


    public void updateAll(boolean selected){
        this.setValue(selected);
        if (semaphore != null) semaphore.setState(selected);
        for (CustomSwitch checkbox : checkBoxes){
            checkbox.setSelected(selected);
        }
        for (ActuatorSpawnButton a : spawnButtons){
            a.updateColor();
        }
    }

    public NonStandardBooleanSemaphore createSemaphore(boolean state){
        NonStandardBooleanSemaphore s = new NonStandardBooleanSemaphore(state);
        this.addSemaphore(s);
        return s;
    }


    public void waitTrue(){
        if (semaphore != null) semaphore.waitState(true);
    }

    public Actuator(String name, String author, boolean value, ActuatorManager actuatorManager) {
        this.name = name;
        this.author = author;
        this.value = value;
        actuatorManager.addControl(this);
        createSemaphore(value);

        this.originalName = name;
    }

    public void addActuatorSpawnButton(ActuatorSpawnButton actuatorSpawnButton){
        this.spawnButtons.add(actuatorSpawnButton);
    }

    public String getOriginalName() {
        return originalName;
    }

    public boolean isValue() {
        return value;
    }

    public void setValue(boolean value) {
        this.value = value;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public String getAuthor() {
        return author;
    }

    public void spawnInOwnFrame(){
        xCoord += 100;
        yCoord += 100;
        JFrame frame = new JFrame(name);
        JFrame.setDefaultLookAndFeelDecorated(true);
        frame.setLocation(xCoord, yCoord);
        frame.add(generateControlGUI());
        frame.pack();
        frame.setVisible(true);
    }

    public JPanel generateControlGUI(){
        JPanel panel = new JPanel();
        panel.setOpaque(true);
        panel.setBackground(new Color(130,130,130));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JPanel textPanel = new JPanel(new BorderLayout());
        textPanel.setPreferredSize(new Dimension(100, 30));
        JTextPane title = new JTextPane();
        title.setText(name);
        title.setEditable(false);

        SimpleAttributeSet attribs = new SimpleAttributeSet();
        StyleConstants.setAlignment(attribs, StyleConstants.ALIGN_CENTER);
        title.setParagraphAttributes(attribs, true);

        title.setFont(new Font(title.getFont().getName(), Font.BOLD, title.getFont().getSize()+2));
        textPanel.add(title);
        JScrollPane jScrollPane = new JScrollPane(textPanel);
        panel.add(jScrollPane);
        panel.add(new JLabel("auth: " + author));

        CustomSwitch toggleButton = new CustomSwitch(this, value);
        panel.add(toggleButton);
        toggleButton.setSelected(value);
        checkBoxes.add(toggleButton);

        panel.add(new ActuatorSpawnButton(this));

        Border border1 = BorderFactory.createLineBorder(new Color(230,230,230),30);


        panel.setBorder(border1);

        return panel;
    }

}
