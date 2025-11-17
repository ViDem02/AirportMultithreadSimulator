package com.GUI.UI.SCP;

import com.GUI.UI.Actuators.ActuatorManager;
import com.GUI.UI.Actuators.ActuatorSpawnButton;
import com.GUI.UI.GuiSliders.GUISliderManager;
import com.GUI.UI.Masks.*;
import com.Utilities.Clock.V2.ClockTimerV2;
import com.Utilities.Clock.V2.ClockV2;

import javax.swing.*;
import java.awt.*;

public class SCPWindow {

    private ClockV2 clock;
    private GUISliderManager guiSliderManager;
    private ActuatorManager actuatorManager;

    private MaskManager<Mask> masks;

    public SCPWindow(ClockV2 clock, GUISliderManager guiSliderManager, ActuatorManager actuatorManager, MaskManager<Mask> maskManager) {
        this.clock = clock;
        this.guiSliderManager = guiSliderManager;
        this.actuatorManager = actuatorManager;
        this.masks = maskManager;
    }

    public void generateGUI(){
        //Satanic Control Panel (for some reason)
        JFrame frame = new JFrame("SCP");
        JFrame.setDefaultLookAndFeelDecorated(true);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel general = new JPanel();
        general.setLayout(new BoxLayout(general, BoxLayout.Y_AXIS));
        JPanel buttons = new JPanel(new GridLayout(4, 2));
        JPanel clockPanel = new JPanel();
        clockPanel.setLayout(new BoxLayout(clockPanel, BoxLayout.Y_AXIS));
        JPanel textLabel = new JPanel(new GridLayout(1,1));
        JLabel clockTitle = new JLabel("CLOCK:");
        clockTitle.setFont(new Font(clockTitle.getFont().getName(), Font.BOLD, clockTitle.getFont().getSize()+2));
        textLabel.add(clockTitle);
        clockPanel.add(textLabel);
        clockPanel.setOpaque(true);
        textLabel.setBackground(new Color(200,200,200));
        JPanel clockGridPanel = new JPanel(new GridLayout(1, 3));

        JButton tower = new JButton("TOWER");
        tower.addActionListener(e -> MuskWindow.generateGUI(MaskTypes.TOWER, masks));
        JButton airplane = new JButton("AIRPLANE");
        airplane.addActionListener(e -> MuskWindow.generateGUI(MaskTypes.AIRPLANE, masks));
        JButton passengers = new JButton("PASSENGERS");
        passengers.addActionListener(e -> MuskWindow.generateGUI(MaskTypes.PASSENGER, masks));
        JButton runways = new JButton("RUNWAYS");
        runways.addActionListener(e -> MuskWindow.generateGUI(MaskTypes.RUNWAY, masks));
        JButton gate = new JButton("GATE");
        gate.addActionListener(e -> MuskWindow.generateGUI(MaskTypes.GATE, masks));
        JButton actuators = new JButton("ACTUATORS");
        actuators.addActionListener(e -> actuatorManager.generateGUI());
        JButton sliders = new JButton("SLIDERS");
        sliders.addActionListener(e -> guiSliderManager.generateGUI());
        JButton test = new JButton("TEST");
        test.addActionListener(e -> MuskWindow.generateGUI(MaskTypes.TEST, masks));

        buttons.add(tower);
        buttons.add(airplane);
        buttons.add(passengers);
        buttons.add(runways);
        buttons.add(gate);
        buttons.add(actuators);
        buttons.add(sliders);
        buttons.add(test);



        JTextArea clockTick = new JTextArea(1, 5 );
        clockTick.setText(String.valueOf(clock.getTime()));
        clock.getGuiKeptTime().addJTextAreas(clockTick);
        JButton spawnRegulator = new JButton("SLIDER");
        spawnRegulator.addActionListener(e -> {
            clock.getSlider().generateGUI();
        });

        ActuatorSpawnButton actuatorSpawnButton = new ActuatorSpawnButton(clock.getActuator());

        clockGridPanel.add(clockTick);
        clockGridPanel.add(spawnRegulator);
        clockGridPanel.add(actuatorSpawnButton);

        general.add(buttons);
        clockPanel.add(clockGridPanel);
        general.add(clockPanel);
        frame.add(general);
        frame.pack();
        frame.setVisible(true);
    }


    public static void main(String[] args) {

        MaskManager<Mask> maskMaskManager = new MaskManager<>();




        GUISliderManager guiSliders = new GUISliderManager();
        ActuatorManager actuators = new ActuatorManager();

        ClockTimerV2 clockTimerV2 = new ClockTimerV2("CLOCK TIMER", actuators, guiSliders);
        ClockV2 clockV2 = new ClockV2("CLOCK", 0, clockTimerV2);

        ClockTimerV2 clockTimerV22 = new ClockTimerV2("CLOCK TIMER", actuators, guiSliders);
        ClockV2 clockV22 = new ClockV2("CLOCK", 0, clockTimerV2);

        SCPWindow scpWindow = new SCPWindow(clockV2, guiSliders, actuators, maskMaskManager);
        scpWindow.generateGUI();
    }

}
