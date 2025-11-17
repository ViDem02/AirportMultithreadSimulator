package com.GUI.UI.Masks;

import com.Utilities.IDs.Id;

import javax.swing.*;
import java.util.ArrayList;

public abstract class Mask {

    String name;
    Id id;
    int index = 0;

    public Mask(String name, Id id) {
        this.name = name;
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public Id getId() {
        return id;
    }

    public abstract JPanel getGuiMask();

}
