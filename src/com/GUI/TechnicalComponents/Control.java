package com.GUI.TechnicalComponents;

public class Control {

    private String name;
    private String originalName;
    private String author;
    private boolean value;

    public Control(String name, String author, boolean value, ControlManager controlManager) {
        this.name = name;
        this.author = author;
        this.value = value;
        controlManager.addControl(this);

        this.originalName = name;
    }

    public String getOriginalName() {
        return originalName;
    }

    public boolean isValue() {
        return value;
    }

    public void setValue(boolean value) {
        this.value = value;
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


}
