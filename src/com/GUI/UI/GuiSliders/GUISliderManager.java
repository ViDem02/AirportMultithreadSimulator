package com.GUI.UI.GuiSliders;

import com.Utilities.IDs.Id;
import com.Utilities.IDs.IdAuthors;
import com.Utilities.IDs.IdPrefixes;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.util.ArrayList;
import java.util.Hashtable;

/*
 * A simple swing slider example with different constructors
 */

public class GUISliderManager extends ArrayList<GUISlider> {

    int currentIndex = 0;
    boolean changingDimentions = false;

    JTextField textField;
    JSlider slider;
    JFrame frame;
    JLabel label;
    JPanel panel;
    JButton button;
    JComboBox<String> comboBox;



    int regulatorIndex = 0;

    ItemListener comboItemListener = new ItemListener() {
        @Override
        public void itemStateChanged(ItemEvent evt) {
            JComboBox cb = (JComboBox) evt.getSource();

            Object item = evt.getItem();

            if (evt.getStateChange() == ItemEvent.SELECTED) updateGUI();
        }
    };

    ActionListener buttonActionListener = new ActionListener() {
        public void actionPerformed(ActionEvent e){
            try{
                slider.setValue(Integer.parseInt(textField.getText()));
                currentReg().setValue(getDisplayed());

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
            currentReg().setValue(slider.getValue());
        }
    };


    public GUISliderManager() {

        if (GraphicsEnvironment.isHeadless()) {
            return;
        }

        //Generate frame
        frame = new JFrame("REGULATORS MANGER");
        JFrame.setDefaultLookAndFeelDecorated(true);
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

    }



    public void setJSliderSegments(){
        changingDimentions = true;
        int min = currentReg().getMin();
        int max = currentReg().getMax();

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



    public void updateGUI(){
        System.out.println(comboBox.getSelectedItem());
        for (int i = 0; i < this.size(); i++){
            if (comboBox.getSelectedItem() == this.get(i).getName()){
                currentIndex = i;
                break;
            }
        }
        setJSliderSegments();
        textField.setText(String.valueOf(getDisplayed()));
        slider.setValue(getDisplayed());
        label.setText(currentReg().getAuthor());
    }


    public void generateComboBox(){
        String[] s1 = new String[this.size()];
        for (int i = 0 ; i < this.size(); i++){
            s1[i] = this.get(i).getName();
        }
        comboBox = new JComboBox<>(s1);
        comboBox.addItemListener (comboItemListener);
    }




    public void generateGUI() {
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }
        if (this.size() == 0) {
            System.out.println("No regulators have been added");
            return;
        }

        generateComboBox();

        //Add everything in panel
        panel.add(comboBox);
        panel.add(slider);
        panel.add(textField);
        panel.add(button);
        panel.add(label);

        //Spawn Frame
        frame.add(panel);
        frame.pack();
        frame.setVisible(true);

        updateGUI();

    }




    public void addRegulator(GUISlider regulator) throws Exception{
        int qtaFound = 0;
        for (GUISlider reg : this){
            if (reg.getOriginalName().equals(regulator.getName())) {
                qtaFound = qtaFound + 1;
            }
        }
        if (regulator.getMin() >= regulator.getMax()) throw new Exception("The regulator's min (" + regulator.getMin() + ") >= max (" + regulator.getMax() + ")");
        if (regulator.getValue() < regulator.getMin()) throw new Exception("The regulator's value (" + regulator.getValue() + ") < min (" + regulator.getMin() + ")");
        if (regulator.getValue() > regulator.getMax()) throw new Exception("The regulator's value (" + regulator.getValue() + ") > max (" + regulator.getMax() + ")");
        if (qtaFound > 0) regulator.setName(regulator.getName() + " (" + qtaFound + ")");
        this.add(regulator);
        regulator.setIndex(this.size()-1);
    }



    public Id getNewRegulatorId(){
        regulatorIndex++;
        return new Id(IdPrefixes.REG, IdAuthors.RGLTS_MGR, regulatorIndex);
    }

    public int getDisplayed(){
        return currentReg().getValue();
    }

    public GUISlider currentReg(){
        return this.get(currentIndex);
    }










    public static void main(String[] args) {
        GUISliderManager regulatorsManager = new GUISliderManager();

        try {
            new GUISlider("indicatore", "MAIN", 0, 100, 100, regulatorsManager);
            new GUISlider("indicatore", "MAIN", 10, 50, 30,regulatorsManager);
            new GUISlider("indicatore", "MAIN", 10, 50, 30,regulatorsManager);
            new GUISlider("indicatore", "MAIN", 10, 50, 30,regulatorsManager);
            //regulatorsManager.addRegulator(new Regulator("indicatore", "MAIN", 10, 0, 30));
            //regulatorsManager.addRegulator(new Regulator("indicatore", "MAIN", 10, 50, 0));
            //regulatorsManager.addRegulator(new Regulator("indicatore", "MAIN", 10, 50, 60));
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        try {
            regulatorsManager.generateGUI();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}