package com.Utilities.Clock.OLD;


/*Semaforo in Java implementato come nel libro a pag.282*/
/*
 * sychronized: realizza la mutua esclusione
 */

public class ClockOLD {

	private String name;
	private int time;
	private Boolean verbose;

	public ClockOLD(String name, int time, Boolean verbose, ClockTimerOLD clockTimer) {
		this.name = name;
		this.time = time;
		this.verbose = verbose;
		clockTimer.addClock(this);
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
		}
	}

	public int getTime() {
		return time;
	}
}
