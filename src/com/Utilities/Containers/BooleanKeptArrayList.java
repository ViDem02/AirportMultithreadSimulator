package com.Utilities.Containers;

import com.Utilities.Semaphore.NonStandardBooleanSemaphore;

import java.util.ArrayList;
import java.util.Collection;

public class BooleanKeptArrayList<T> extends ArrayList<T> {

    NonStandardBooleanSemaphore hasElementsKeeper = new NonStandardBooleanSemaphore(false);

    public NonStandardBooleanSemaphore getHasElementsKeeper() {
        return hasElementsKeeper;
    }


    public ArrayList<T> rudeTake() {
        ArrayList<T> r =  new ArrayList<>(this);
        this.clear();
        hasElementsKeeper.setState(false);
        return r;
    }

    public ArrayList<T> waitAndTake() {
        hasElementsKeeper.waitState(true);
        System.out.println("TRUE TRUE TRUE TRUE");
        return new ArrayList<>(this);
    }

    @Override
    public boolean addAll(Collection<? extends T> c) {
        System.out.println("ADDED Size = " + this.size());
        super.addAll(c);
        hasElementsKeeper.setState(true);
        return true;
    }


    public void waitListToBeEmpty(){
        hasElementsKeeper.waitState(false);
    }
}
