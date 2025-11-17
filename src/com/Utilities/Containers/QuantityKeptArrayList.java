package com.Utilities.Containers;

import com.Utilities.Semaphore.QuantitySemaphore;

import java.util.ArrayList;
import java.util.Collection;

public class QuantityKeptArrayList<T> extends ArrayList<T> {

    QuantitySemaphore hasElementsKeeper = new QuantitySemaphore(0);

    public QuantitySemaphore getQuantityKeeper() {
        return hasElementsKeeper;
    }


    public T waitAndTake() {
        hasElementsKeeper.takeResource();
         return this.remove(this.size()-1);
    }

    @Override
    public boolean add(T t) {
        super.add(t);
        hasElementsKeeper.releaseResource();
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends T> c) {
        for(T t: c)
            add(t);
        return true;
    }




}
