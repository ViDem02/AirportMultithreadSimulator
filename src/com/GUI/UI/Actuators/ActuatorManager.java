package com.GUI.UI.Actuators;

import com.GUI.TechnicalComponents.Control;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.text.DefaultStyledDocument;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.util.ArrayList;


public class ActuatorManager extends ArrayList<Actuator>{


    JFrame f;

    final int BOTTOM_PADDING = 50;
    final int LEFT_PADDING = 0;
    final int RIGHT_PADDING = 50;
    final int TOP_PADDING = 0;

    final String BUTTON_TEXT = "BUTTON ";




    public void addControl(Actuator statusKeeper){
        int findings = 0;

        for (Actuator stat : this){
            if (stat.getOriginalName().equals(statusKeeper.getName())) findings = findings + 1;
        }

        if (findings > 0) statusKeeper.setName(statusKeeper.getName() + " (" + findings + ")");

        this.add(statusKeeper);
    }

    public int findColumns(int elements){
        for (int i = 3; i < 100; i++){
            if(elements%i == 0) return i;
        }
        return 3;
    }


    public void generateGUI(){
        f = new JFrame("CONTROL MANGER");
        JFrame.setDefaultLookAndFeelDecorated(true);

        f.setLocation(0, 600);


        int columns = findColumns(this.size());
        System.out.println("Columns = " + columns);
        int rows = this.size() / columns;
        f.setLayout(new GridLayout(rows, columns));

        for(int i = 0; i < this.size(); i++) {
            f.add(this.get(i).generateControlGUI());
        }


        //setting grid layout of 3 rows and 3 columns
        f.pack();
        f.setVisible(true);
    }

    public static void main(String[] args) {
        ActuatorManager statMan = new ActuatorManager();
        //Wall of confusion


        for (int i = 0; i < 5; i++) new Actuator("AIRPLANE START", "MAIN", false, statMan);
        for (int i = 0; i < 5; i++) new Actuator("Statusfoijwgoirnbo", "MAIN", true, statMan);

        statMan.generateGUI();

    }


}
