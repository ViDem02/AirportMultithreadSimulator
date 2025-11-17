package com.GUI.SharedVariables;

import javax.swing.*;
import java.util.ArrayList;

public class GuiKept<T> {
    private T t;
    private GuiKeptFunction guiKeptFunction;
    private ArrayList<JTextArea> jTextAreas = new ArrayList<JTextArea>();
    private ArrayList<Integer> minCols= new ArrayList<>();

    public GuiKept(T initialValue) {
        this.t = initialValue;
    }

    public T get() {
        return t;
    }

    public void set(T t) {
        this.t = t;
        for (JTextArea jTextArea : jTextAreas) {
            jTextArea.setText(t.toString());
            jTextArea.setEditable(false);
        }
    }

    public void addJTextAreas(JTextArea e){
        this.jTextAreas.add(e);
        e.setEditable(false);
        this.minCols.add(e.getColumns());
    }


    public GuiKeptFunction getGuiKeptFunction() {
        return guiKeptFunction;
    }

    @Override
    public String toString() {
        return t.toString();
    }
}
