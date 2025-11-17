package com.GUI.UI.Masks;

import com.GUI.SharedVariables.GuiKept;
import com.Passengers.StandardLocations;
import com.Utilities.IDs.Id;

import javax.swing.*;
import java.awt.*;

import static com.GUI.UI.Fields.DataField.createDataField;
import static com.GUI.UI.Fields.ExtendedDataField.createExtendedDataField;
import static com.GUI.UI.Fields.Title.createTitle;

public class PassengerMask extends Mask{


    GuiKept<String> location;
    GuiKept<StandardLocations> destination;
    GuiKept<String> history;

    public PassengerMask(String name, Id id, GuiKept<String> location, GuiKept<StandardLocations> destination, GuiKept<String> history) {
        super(name, id);
        this.location = location;
        this.destination = destination;
        this.history = history;
    }

    @Override
    public JPanel getGuiMask() {
        JPanel p1 = new JPanel();
        p1.add(createTitle("PASSENGER"));
        p1.setLayout(new BoxLayout(p1, BoxLayout.Y_AXIS));
        p1.add(createDataField(location, "Current location"));
        p1.add(createDataField(destination, "Destination"));
        p1.add(createExtendedDataField(history, "Movements history"));
        return p1;
    }
}
