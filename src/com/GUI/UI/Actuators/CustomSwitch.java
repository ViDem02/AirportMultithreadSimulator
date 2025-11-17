package com.GUI.UI.Actuators;

import com.Utilities.Files.FileManager;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class CustomSwitch extends JPanel {

    private boolean selected;

    private final String GREEN_PATH = FileManager.getConfigFilePath("ButtonGreen.png");
    private final String RED_PATH = FileManager.getConfigFilePath("ButtonRed.png");
    private Actuator actuator;
    private ImageIcon imageIcon = new ImageIcon();

    public CustomSwitch(Actuator actuator, Boolean state) {
        selected = state;
        this.actuator = actuator;
        createBackground();

    }

    public void updateBackground(){
        System.out.println("UPDATE");
        try{
            if (!this.selected){
                imageIcon.setImage(ImageIO.read(new File(RED_PATH)));
            }else{
                imageIcon.setImage(ImageIO.read(new File(GREEN_PATH)));
            }
        }catch (Exception e){

        }
        this.validate();
        this.repaint();
    }

    ActionListener actionListener = new ActionListener() {
        public void actionPerformed(ActionEvent actionEvent) {
            selected = !selected;
            actuator.updateAll(selected);
        }
    };

    public void createBackground(){
        BufferedImage myPicture = null;
        try {
            this.removeAll();
            if (!this.selected){
                imageIcon.setImage(ImageIO.read(new File(RED_PATH)));
            }else{
                imageIcon.setImage(ImageIO.read(new File(GREEN_PATH)));
            }
            JButton picLabel = new JButton(imageIcon);
            picLabel.setPreferredSize(new Dimension(80, 80));
            picLabel.addActionListener(actionListener);
            this.add(picLabel);
            this.revalidate();
            this.repaint();
        } catch (IOException e) {
            e.printStackTrace();
        }

    }



    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
        updateBackground();
    }
}
