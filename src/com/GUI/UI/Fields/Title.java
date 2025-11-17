package com.GUI.UI.Fields;

import com.GUI.SharedVariables.GuiKept;

import javax.swing.*;
import java.awt.*;

public class Title {

    public static final int minCol = 30;


    public static JPanel createTitle(String title){
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(1,1));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font(titleLabel.getFont().getName(), Font.PLAIN, titleLabel.getFont().getSize()+10));
        titleLabel.setOpaque(true);
        titleLabel.setBackground(new Color(0, 0, 0));
        titleLabel.setForeground(new Color(255, 255,255));
        panel.add(titleLabel);
        return panel;
    }

    public static void main(String[] args) {
        JFrame f = new JFrame("Text Field Examples");
        JFrame.setDefaultLookAndFeelDecorated(true);
        f.getContentPane().setLayout(new FlowLayout());
        JPanel p = new JPanel(new GridLayout(2, 1));




        p.add(createTitle("Current Operation"));
        p.add(createTitle("Current Operation"));

        f.getContentPane().add(p);
        f.pack();
        f.setVisible(true);

    }

}
