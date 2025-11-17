package com.GUI.UI.VisualContainerMonitor;

import com.GUI.UI.Actuators.Actuator;
import com.Passengers.Passenger;
import com.Utilities.Files.FileManager;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class CustomIndicator extends JPanel {

    private boolean selected;

    private final String GREEN_PATH = FileManager.getConfigFilePath("GreenPerson.png");
    private final String RED_PATH = FileManager.getConfigFilePath("NoPerson.png");
    private Actuator actuator;
    private ImageIcon imageIcon = new ImageIcon();
    private Passenger passenger = null;



    public CustomIndicator(Boolean state) {
        selected = state;
        createBackground();
    }

    public void setPassenger(Passenger passenger){
        this.passenger = passenger;
    }

    public void removePassenger(){
        this.passenger = null;
    }

    public void updateBackground(){

            if (!this.selected){
                try {
                    imageIcon.setImage(ImageIO.read(new File(RED_PATH)));
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }else{
                try {
                    imageIcon.setImage(ImageIO.read(new File(GREEN_PATH)));
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }



        this.validate();
        this.repaint();
    }

    public static void infoBox(String infoMessage, String titleBar)
    {
        JOptionPane.showMessageDialog(null, infoMessage, "InfoBox: " + titleBar, JOptionPane.INFORMATION_MESSAGE);
    }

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
            picLabel.addActionListener(e -> {
                if (passenger != null) infoBox("ID = " + passenger.getId() + "    NAME = " + passenger.getName(), "PASSENGER ID");
            });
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
