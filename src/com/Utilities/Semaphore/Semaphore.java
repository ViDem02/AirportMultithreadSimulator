package com.Utilities.Semaphore;
/*Semaforo in Java implementato come nel libro a pag.282*/
/*
 * sychronized: realizza la mutua esclusione
 */


import com.GUI.TechnicalComponents.StatusKeeper;
import com.GUI.TechnicalComponents.StatusKeeperManager;
import com.GUI.StatusKeeperTypes;
import com.Utilities.Clock.V2.ClockV2;

public class Semaphore {

    private final String NOBODY = "nobody";

    private int value;
    private StatusKeeper valueStatusKeeper;
    private StatusKeeper userStatusKeeper;
    private String currentUser = NOBODY;
    private int debugWait;
    private boolean waitDebugTime;
    private ClockV2 sleepClock;

    public Semaphore(int value, boolean waitDebugTime, String name, int debugWait, StatusKeeperManager statusKeeperManager, ClockV2 sleepClock) {
        this.value = value;
        this.debugWait = debugWait;
        this.waitDebugTime = waitDebugTime;
        this.sleepClock = sleepClock;

        this.valueStatusKeeper = new StatusKeeper( "[SMPH] " + name + " VALUE", name, String.valueOf(value), StatusKeeperTypes.SEMAPHORE_VALUE, statusKeeperManager);
        this.userStatusKeeper = new StatusKeeper("[SMPH]" + name + " USER",  name, currentUser, StatusKeeperTypes.SEMAPHORE_USER, statusKeeperManager);
    }

    /*
     * synchronized utilizzato come modificatore di un metodo mette tutte le righe del metodo in mutua esclusione
     */

    private void updateIndicators(){
        valueStatusKeeper.setValue(String.valueOf(value));
        userStatusKeeper.setValue(currentUser);
    }



    synchronized public void takeResource(String currentUser, boolean usedUntilRelese) {
        while(value == 0) {
            try {
                wait(); //Sospende l'esecuzione del thread e lo mette in una lista d'attesa
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        value--;
        if (waitDebugTime) sleepClock.sleepTicks(debugWait);
        if (!usedUntilRelese) {
            this.currentUser = currentUser;
            userStatusKeeper.setValue(currentUser);
        }
        valueStatusKeeper.setValue(String.valueOf(value));
    }

    public void addStatusKeeperToSemaphore(StatusKeeperManager statusKeeperManager, String name) {
        this.valueStatusKeeper = new StatusKeeper( "[SMPH] " + name + " VALUE", name, String.valueOf(value), StatusKeeperTypes.SEMAPHORE_VALUE, statusKeeperManager);
    }

    public void releaseResource() {
        synchronized (this){ // secondo esempio di utilizzo di synchronized: definisco all'interno la sezione critica
            value++;
            notify(); //notifica ai thread che il primo della lista di attesa ora pu� essere eseguito
            this.currentUser = NOBODY;
            updateIndicators();
        }
    }


    public int getValue() {
        return value;
    }

}

