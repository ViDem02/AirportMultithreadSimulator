package com.Utilities.Semaphore;
/*Semaforo in Java implementato come nel libro a pag.282*/
/*
 * sychronized: realizza la mutua esclusione
 */


import com.GUI.TechnicalComponents.StatusKeeper;
import com.GUI.TechnicalComponents.StatusKeeperManager;
import com.GUI.StatusKeeperTypes;
import com.Utilities.Clock.V2.ClockV2;

public class BooleanSemaphore {


    private boolean value;
    private StatusKeeper valueStatusKeeper;
    private int debugWait;
    private boolean waitDebugTime;
    private ClockV2 sleepClock;
    private StatusKeeper statusKeeperToUpdate;


    public BooleanSemaphore(boolean value, boolean waitDebugTime, String name, int debugWait, StatusKeeperManager statusKeeperManager, ClockV2 sleepClock) {
        this.sleepClock = sleepClock;
        this.value = value;
        this.debugWait = debugWait;
        this.waitDebugTime = waitDebugTime;

        this.valueStatusKeeper = new StatusKeeper( "[SMPH] " + name + " VALUE", name, String.valueOf(value), StatusKeeperTypes.SEMAPHORE_VALUE, statusKeeperManager);
    }

    public BooleanSemaphore(boolean value) {
        this.value = value;
    }

    /*
     * synchronized utilizzato come modificatore di un metodo mette tutte le righe del metodo in mutua esclusione
     */


    public StatusKeeper getStatusKeeperToUpdate() {
        return statusKeeperToUpdate;
    }

    public void setStatusKeeperToUpdate(StatusKeeper statusKeeperToUpdate) {
        this.statusKeeperToUpdate = statusKeeperToUpdate;
    }

    synchronized public void waitTrueAndSetFalse() {
        while(!value) {
            try {
                wait(); //Sospende l'esecuzione del thread e lo mette in una lista d'attesa
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        value = false;
        if (waitDebugTime) sleepClock.sleepTicks(debugWait);
        if (valueStatusKeeper != null) valueStatusKeeper.setValue(String.valueOf(value));
        if (statusKeeperToUpdate != null) statusKeeperToUpdate.setValue(String.valueOf(value));
    }


    public void addStatusKeeperToSemaphore(StatusKeeperManager statusKeeperManager, String name) {
        this.valueStatusKeeper = new StatusKeeper( "[SMPH] " + name + " VALUE", name, String.valueOf(value), StatusKeeperTypes.SEMAPHORE_VALUE, statusKeeperManager);
    }




    public void setTrue() {
        synchronized (this){ // secondo esempio di utilizzo di synchronized: definisco all'interno la sezione critica
            value = true;
            notify(); //notifica ai thread che il primo della lista di attesa ora pu� essere eseguito
            if (valueStatusKeeper != null) valueStatusKeeper.setValue(String.valueOf(value));
            if (statusKeeperToUpdate != null) statusKeeperToUpdate.setValue(String.valueOf(value));
        }
    }


    public boolean getValue() {
        return value;
    }

}

