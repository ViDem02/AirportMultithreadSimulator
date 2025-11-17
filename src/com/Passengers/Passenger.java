package com.Passengers;

import com.GUI.SharedVariables.GuiKept;
import com.GUI.TechnicalComponents.StatusKeeper;
import com.GUI.TechnicalComponents.StatusKeeperManager;
import com.GUI.StatusKeeperTypes;
import com.GUI.UI.Masks.Mask;
import com.GUI.UI.Masks.MaskManager;
import com.GUI.UI.Masks.PassengerMask;
import com.Utilities.IDs.Id;

import java.util.ArrayList;

public class Passenger {
    private String name;
    private GuiKept<String> location = new GuiKept<>(StandardLocations.UNKNOWN_LOCATION.toString());
    private String author;
    private GuiKept<StandardLocations> destination;

    private GuiKept<String> history = new GuiKept<>("");

    private int locationNumber = 0;

    private Id id;


    public Passenger(String name, Id id, String author, StandardLocations destination, MaskManager<Mask> maskMaskManager) {
        this.name = name;
        this.id = id;
        this.author = author;
        this.destination = new GuiKept<>(destination);

        maskMaskManager.add(new PassengerMask(name, id, location, this.destination, history));
    }

    public void setLocation(String location) {
        this.location.set(location);
        locationNumber++;
        history.set(history.get() + locationNumber +  "> " + location + "\n");
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location.get();
    }


    public Id getId() {
        return id;
    }

    public String getAuthor() {
        return author;
    }

    public StandardLocations getDestination() {
        return destination.get();
    }

    @Override
    public String toString() {
        return "Passenger{" +
                "name='" + name + '\'' +
                ", location='" + location + '\'' +
                ", author='" + author + '\'' +
                ", destination='" + destination + '\'' +
                ", id=" + id +
                '}';
    }
}
