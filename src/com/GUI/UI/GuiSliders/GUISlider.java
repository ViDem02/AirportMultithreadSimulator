package com.GUI.UI.GuiSliders;

import com.GUI.SharedVariables.GuiKept;
import com.Utilities.IDs.Id;

import javax.swing.*;

public class GUISlider {

    private String name;
    private String originalName;
    private String author;
    private int max;
    private int min;
    private GuiKept<Integer> value;
    private int index;
    private Id id;
    GUISliderManager guiSliderManager;

    public GUISlider(String name, String author, int min, int max, int value, GUISliderManager guiSliderManager)  {
        this.name = name;
        this.originalName = name;
        this.author = author;
        this.max = max;
        this.min = min;
        this.value = new GuiKept<>(value);
        this.guiSliderManager = guiSliderManager;
        this.id = guiSliderManager.getNewRegulatorId();
        try {
            guiSliderManager.addRegulator(this);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String getOriginalName() {
        return originalName;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public int getValue() {
        return value.get();
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setValue(int value) {
        this.value.set(value);
    }

    public GuiKept<Integer> getGUIKeptValue(){
        return value;
    }

    public JPanel getSpawnSwitch(){
        return GuiSliderSpawnButton.generateGUI(this);
    }

    public String getName() {
        return name;
    }

    public String getAuthor() {
        return author;
    }

    public int getMax() {
        return max;
    }

    public int getMin() {
        return min;
    }

    public Id getId() {
        return id;
    }

    public void generateGUI(){
        new GUISliderWindow(guiSliderManager, id);
    }
}
