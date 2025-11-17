package com.GUI.UI.GuiSliders;

import com.Utilities.IDs.Id;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Hashtable;

/*
 * A simple swing slider example with different constructors
 */

public class GUISliderWindow {

    boolean changingDimentions = false;

    JTextField textField;
    JSlider slider;
    JFrame frame;
    JLabel label;
    JPanel panel;
    JButton button;

    GUISliderManager regulatorsManager;
    GUISlider currentReg;



    ActionListener buttonActionListener = new ActionListener() {
        public void actionPerformed(ActionEvent e){
            try{
                slider.setValue(Integer.parseInt(textField.getText()));
                currentReg.setValue(getDisplayed());

            }catch (Exception ex){
                JOptionPane.showMessageDialog(frame,"Exeption: " + ex);
            }
        }
    };


    ChangeListener sliderChangeListener = new ChangeListener(){
        @Override
        public void stateChanged(ChangeEvent ce) {
            if (changingDimentions) return;
            textField.setText(String.valueOf((slider.getValue())));
            currentReg.setValue(slider.getValue());
        }
    };


    public GUISliderWindow(GUISliderManager regulatorsManager, Id id) {

        this.regulatorsManager = regulatorsManager;

        //Generate frame
        frame = new JFrame("REGULATORS MANGER");
        JFrame.setDefaultLookAndFeelDecorated(true);


        //Generate the panel
        panel = new JPanel();

        //Generate slider
        slider = new JSlider();
        slider.setPreferredSize(new Dimension(500, 50));
        slider.addChangeListener(sliderChangeListener);

        //Generate text field
        textField = new JTextField(3);

        //Generate button
        button = new JButton("SET");
        button.addActionListener(buttonActionListener);

        //Generate label
        label = new JLabel("AUTHOR-AUTHOR-AUTHOR-AUTHOR");

        try {
            generateGUI(id);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }




    public void setJSliderSegments(){
        changingDimentions = true;
        int min = currentReg.getMin();
        int max = currentReg.getMax();

        slider.setMinimum(min);
        slider.setMaximum(max);


        int segmentdistance = (max - min)/5;

        Hashtable position = new Hashtable();

        for (int i = 0; i < 6; i++){
            int val = min + (segmentdistance*i);
            position.put(val, new JLabel(String.valueOf(val)));
        }

        slider.setPaintLabels(true);

        slider.setLabelTable(position);

        changingDimentions = false;
    }



    public void findRegById(Id id){
        for (GUISlider r : regulatorsManager){
            if (r.getId() == id){
                this.currentReg = r;
            }
        }
    }



    public void generateGUI(Id id) throws Exception {

        findRegById(id);
        if (currentReg == null) return;

        //Add everything in panel
        JPanel newPanel = new JPanel(new GridLayout(2, 1));
        JLabel nameLabel = new JLabel(currentReg.getName());
        JLabel idLabel = new JLabel(currentReg.getId().toString());
        idLabel.setFont(new Font(idLabel.getFont().getName(), Font.PLAIN, idLabel.getFont().getSize()-3));
        nameLabel.setFont(new Font(idLabel.getFont().getName(), Font.BOLD, idLabel.getFont().getSize()+2));

        newPanel.add(nameLabel);
        newPanel.add(idLabel);
        newPanel.setBorder(new EmptyBorder(0, 0, 0, 100));
        panel.add(newPanel);
        slider.setBackground(new Color(100, 100, 100));
        slider.setOpaque(true);
        panel.add(slider);
        panel.add(textField);
        panel.add(button);
        panel.add(label);

        //Spawn Frame
        frame.add(panel);
        frame.pack();
        frame.setVisible(true);

        setJSliderSegments();
        textField.setText(String.valueOf(getDisplayed()));
        slider.setValue(getDisplayed());
        label.setText(currentReg.getAuthor());

    }


    public int getDisplayed(){
        return currentReg.getValue();
    }


    public static void main(String[] args) {

        GUISliderManager regulatorsManager = new GUISliderManager();
        GUISlider regulator = new GUISlider("reg1", "regreg", 500, 1000, 700, regulatorsManager);
        Id id = regulator.getId();
        System.out.print(regulatorsManager.toString());
        GUISliderWindow GUISliderWindow = new GUISliderWindow(regulatorsManager, id);

    }
}