package com.GUI.TechnicalComponents;

import com.GUI.StatusKeeperTypes;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.util.ArrayList;
import java.util.EnumSet;


public class StatusKeeperManager {

    ArrayList<StatusKeeper> statusKeepers = new ArrayList<>();
    ArrayList<String> stringedTypes= new ArrayList<>();
    JComboBox<String> comboBox = new JComboBox<>();

    JFrame f = null;

    final int BOTTOM_PADDING = 50;
    final int LEFT_PADDING = 0;
    final int RIGHT_PADDING = 50;
    final int TOP_PADDING = 0;

    final int START_X = 0;
    final int START_Y = 0;

    ItemListener comboItemListener = new ItemListener() {
        @Override
        public void itemStateChanged(ItemEvent evt) {
            JComboBox cb = (JComboBox) evt.getSource();

            Object item = evt.getItem();

            if (evt.getStateChange() == ItemEvent.SELECTED) refreshGUI(true);
        }
    };

    ActionListener buttonActionListener = new ActionListener() {
        public void actionPerformed(ActionEvent e){
            refreshGUI(false);
        }
    };

    public void addStatusKeeper(StatusKeeper statusKeeper){
        int findings = 0;

        for (StatusKeeper stat : statusKeepers){
            if (stat.getOriginalName().equals(statusKeeper.getName())) findings = findings + 1;
        }

        if (findings > 0) statusKeeper.setName(statusKeeper.getName() + " (" + findings + ")");

        statusKeepers.add(statusKeeper);
    }

    public int findColumns(int elements){
        for (int i = 2; i < 100; i++){
            if(elements%i == 0 && elements != i) return i;
        }
        return 5;
    }

    public JPanel generateStatusKeeperGUI(StatusKeeper stat){
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(new JLabel(stat.getName()));
        panel.add(new JLabel("auth: " + stat.getAuthor()));

        JLabel valueLabel = new JLabel("eijeirjerjieriejriejriejriejriejriejreijriejreijr");
        stat.addLinkedLabel(valueLabel);
        Font font = new Font(valueLabel.getFont().getName(), Font.BOLD, 15);
        valueLabel.setFont(font);
        panel.add(valueLabel);

        panel.add(new JLabel("type: " + stat.getType()));


        EmptyBorder border1 = new EmptyBorder(TOP_PADDING, LEFT_PADDING, BOTTOM_PADDING, RIGHT_PADDING);

        panel.setBorder(border1);

        return panel;
    }

    public void createTypeListAndAddToCombobox(){
        EnumSet.allOf(StatusKeeperTypes.class)
                .forEach((type) -> {
                    stringedTypes.add(type.toString());
                    comboBox.addItem(type.toString());
                });
    }

    public void refreshGUI(boolean dispose){
        int x = START_X;
        int y = START_Y;
        if (f != null){
            x = f.getX();
            y = f.getY();
            if(dispose) f.dispose();
        };
        f=new JFrame("STATUS KEEPERS MANAGER");
        JFrame.setDefaultLookAndFeelDecorated(true);
        f.add(comboBox);

        JButton b = new JButton("NEW WINDOW");
        b.addActionListener(buttonActionListener);
        f.add(b);

        f.setLocation(x, y);
        for(StatusKeeper stat : statusKeepers) {
             if (stat.getType().toString().equals(comboBox.getSelectedItem())) f.add(generateStatusKeeperGUI(stat));
        }
        int columns = findColumns(statusKeepers.size()+2);
        int rows = statusKeepers.size() / columns;

        f.setLayout(new GridLayout(columns, rows));
        //setting grid layout of 3 rows and 3 columns
        f.pack();
        f.setVisible(true);
        for (StatusKeeper s : statusKeepers){
            System.out.println("UPDATING FOR S =  " + s.getName() + " with value = " + s.getValue());
            s.renderValue();
        }

    }


    public void generateGUI(){

        comboBox.addItemListener(comboItemListener);
        createTypeListAndAddToCombobox();
        refreshGUI(false);

    }

    public static void main(String[] args) {
        StatusKeeperManager statMan = new StatusKeeperManager();
        //Wall of confusion


        for (int i = 0; i < 10; i++) new StatusKeeper("Status", "MAIN", "50", StatusKeeperTypes.AIRPLANE_STATUS, statMan);

        statMan.generateGUI();

    }


}
