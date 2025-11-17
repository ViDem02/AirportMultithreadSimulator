package com.GUI.UI.Fields;

import com.GUI.SharedVariables.GuiKept;

import javax.swing.*;
import java.awt.*;

public class ExtendedDataField {

    public static final int minCol = 30;


    public static JPanel createExtendedDataField(GuiKept guiKept, String title){
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font(titleLabel.getFont().getName(), Font.BOLD, titleLabel.getFont().getSize()+2));
        panel.add(titleLabel);
        JTextArea content = new JTextArea(guiKept.get().toString(), 10, minCol);
        content.setLineWrap(true);

        JScrollPane scroll = new JScrollPane (content,
                JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
        guiKept.addJTextAreas(content);
        panel.add(scroll);
        content.setEditable(false);

        return panel;
    }

    public static void main(String[] args) {
        JFrame f = new JFrame("Text Field Examples");
        JFrame.setDefaultLookAndFeelDecorated(true);
        f.getContentPane().setLayout(new FlowLayout());
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));




        p.add(createExtendedDataField(new GuiKept<>("ciao"), "Current Operation"));
        p.add(createExtendedDataField(new GuiKept<>("ciao"), "Current Operation"));

        f.getContentPane().add(p);
        f.pack();
        f.setVisible(true);

    }

}
