package com.GUI.TechnicalComponents;

public class Regulator {

    private String name;
    private String originalName;
    private String author;
    private int max;
    private int min;
    private int value;
    private int index;

    public Regulator(String name, String author, int min, int max, int value, RegulatorsManager regulatorsManager) throws Exception {
        this.name = name;
        this.originalName = name;
        this.author = author;
        this.max = max;
        this.min = min;
        this.value = value;
        regulatorsManager.addRegulator(this);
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
        return value;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setValue(int value) {
        this.value = value;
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
}
