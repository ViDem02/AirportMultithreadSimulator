package com.GUI.TEST;


/*Semaforo in Java implementato come nel libro a pag.282*/
/*
 * sychronized: realizza la mutua esclusione
 */

import com.GUI.TechnicalComponents.StatusKeeper;
import com.GUI.TechnicalComponents.StatusKeeperManager;
import com.GUI.StatusKeeperTypes;

public class ClockGUI {

	private String name;
	private int time;
	private Boolean verbose;
	private StatusKeeperManager statusKeepermanager;
	private StatusKeeper currentTimeStatus;

	public ClockGUI(String name, int time, Boolean verbose, StatusKeeperManager statusKeepermanager) {
		this.name = name;
		this.time = time;
		this.verbose = verbose;
		this.statusKeepermanager = statusKeepermanager;

		currentTimeStatus = new StatusKeeper("Time for " + name, name, String.valueOf(time), StatusKeeperTypes.CLOCK, statusKeepermanager);

	}

	public String getName() {
		return name;
	}

	/*
	 * synchronized utilizzato come modificatore di un metodo mette tutte le righe del metodo in mutua esclusione
	 */
	synchronized public void waitClockTime(int requirement) {
		while(requirement != time) {
			try {
				wait(); //Sospende l'esecuzione del thread e lo mette in una lista d'attesa
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}

	public void ExecuteTick() {
		synchronized (this){ // secondo esempio di utilizzo di synchronized: definisco all'interno la sezione critica
			time++;
			notify(); //notifica ai thread che il primo della lista di attesa ora pu� essere eseguito
			if (verbose) System.out.println("Clock: [" + name + "] time: [" + time + "]");
			currentTimeStatus.setValue(String.valueOf(time));
		}
	}
}
