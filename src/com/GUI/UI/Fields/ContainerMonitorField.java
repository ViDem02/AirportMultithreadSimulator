package com.GUI.UI.Fields;

import com.GUI.SharedVariables.GuiKept;
import com.GUI.UI.VisualContainerMonitor.VisualContainerMonitor;

import javax.swing.*;
import java.awt.*;

public class ContainerMonitorField {

    public static final int minCol = 30;


    public static JPanel createMonitorField(VisualContainerMonitor monitor, String title){
        GuiKept<Integer> max = monitor.getMax();
        GuiKept<Integer> current = monitor.getCurrent();


        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(2,1));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font(titleLabel.getFont().getName(), Font.BOLD, titleLabel.getFont().getSize()+2));
        panel.add(titleLabel);


        JPanel content = new JPanel();

        content.add(new JLabel("Max: "));
        JTextArea maxTextArea= new JTextArea(1, 4);
        max.addJTextAreas(maxTextArea);
        maxTextArea.setText(max.get().toString());
        content.add(maxTextArea);

        content.add(new JLabel("Current: "));
        JTextArea currentTextArea= new JTextArea(1, 4);
        current.addJTextAreas(currentTextArea);
        currentTextArea.setText(current.get().toString());
        content.add(currentTextArea);

        JButton button = new JButton("VIEW");
        button.addActionListener(e -> {
            monitor.generateGUI();
        });
        content.add(button);


        panel.add(content);

        return panel;
    }

    public static void main(String[] args) {
        JFrame f = new JFrame("Text Field Examples");
        JFrame.setDefaultLookAndFeelDecorated(true);
        f.getContentPane().setLayout(new FlowLayout());
        JPanel p = new JPanel(new GridLayout(2, 1));




        f.getContentPane().add(p);
        f.pack();
        f.setVisible(true);

    }

}
