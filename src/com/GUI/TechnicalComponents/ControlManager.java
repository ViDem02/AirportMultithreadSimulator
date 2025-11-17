package com.GUI.TechnicalComponents;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.awt.*;


public class ControlManager {

    ArrayList<Control> controls = new ArrayList<>();

    JFrame f;

    final int BOTTOM_PADDING = 50;
    final int LEFT_PADDING = 0;
    final int RIGHT_PADDING = 50;
    final int TOP_PADDING = 0;

    final String BUTTON_TEXT = "BUTTON ";

    ActionListener actionListener = new ActionListener() {
        public void actionPerformed(ActionEvent actionEvent) {
            AbstractButton abstractButton = (AbstractButton) actionEvent.getSource();
            boolean selected = abstractButton.getModel().isSelected();
            int index = Integer.parseInt(abstractButton.getText().substring(BUTTON_TEXT.length()));
            System.out.println("Action - selected=" + selected + " number: " + index);
            controls.get(index).setValue(selected);
        }
    };


    public void addControl(Control statusKeeper){
        int findings = 0;

        for (Control stat : controls){
            if (stat.getOriginalName().equals(statusKeeper.getName())) findings = findings + 1;
        }

        if (findings > 0) statusKeeper.setName(statusKeeper.getName() + " (" + findings + ")");

        controls.add(statusKeeper);
    }

    public int findColumns(int elements){
        for (int i = 2; i < 100; i++){
            if(elements%i == 0) return i;
        }
        return 2;
    }

    public JPanel generateControlGUI(Control stat, int i){
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        JLabel title = new JLabel(stat.getName());
        title.setFont(new Font(title.getFont().getName(), Font.BOLD, title.getFont().getSize()+2));
        panel.add(title);
        panel.add(new JLabel("auth: " + stat.getAuthor()));

        JCheckBox toggleButton = new JCheckBox(BUTTON_TEXT + i);
        toggleButton.addActionListener(actionListener);
        panel.add(toggleButton);
        toggleButton.setSelected(controls.get(i).isValue());


        EmptyBorder border1 = new EmptyBorder(TOP_PADDING, LEFT_PADDING, BOTTOM_PADDING, RIGHT_PADDING);

        panel.setBorder(border1);

        return panel;
    }

    public void generateGUI(){
        f = new JFrame("CONTROL MANGER");
        JFrame.setDefaultLookAndFeelDecorated(true);

        f.setLocation(0, 600);

        for(int i = 0; i < controls.size(); i++){
            f.add(generateControlGUI(controls.get(i), i));
        }

        int columns = findColumns(controls.size());
        int rows = controls.size() / columns;

        f.setLayout(new GridLayout(columns, rows));
        //setting grid layout of 3 rows and 3 columns
        f.pack();
        f.setVisible(true);
    }

    public static void main(String[] args) {
        ControlManager statMan = new ControlManager();
        //Wall of confusion


        for (int i = 0; i < 5; i++) new Control("Status", "MAIN", false, statMan);
        for (int i = 0; i < 5; i++) new Control("Status", "MAIN", true, statMan);

        statMan.generateGUI();

    }


}
