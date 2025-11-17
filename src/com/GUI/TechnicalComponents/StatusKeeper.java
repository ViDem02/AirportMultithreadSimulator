package com.GUI.TechnicalComponents;

import com.GUI.StatusKeeperTypes;

import javax.swing.*;
import java.util.ArrayList;

public class StatusKeeper {

    private String name;
    private String originalName;
    private String author;
    private String value;
    private StatusKeeperTypes type;
    private ArrayList<JLabel> linkedLabels = new ArrayList<>();

    public StatusKeeper(String name, String author, String value, StatusKeeperTypes type, StatusKeeperManager statusKeeperManager) {
        this.name = name;
        this.originalName = name;
        this.author = author;
        this.value = value;
        this.type = type;
        statusKeeperManager.addStatusKeeper(this);
    }

    public String getOriginalName() {
        return originalName;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
        for (JLabel l : linkedLabels) l.setText(value);
    }

    public void renderValue(){
        for (JLabel l : linkedLabels){
            l.setText(value);
            System.out.println("VALUE OF INDICATOR =" + value);
        }
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public String getAuthor() {
        return author;
    }

    public void addLinkedLabel(JLabel linkedLabel) {
        linkedLabels.add(linkedLabel);
    }


    public StatusKeeperTypes getType() {
        return type;
    }
}
