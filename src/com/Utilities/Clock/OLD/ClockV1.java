package com.Utilities.Clock.OLD;


/*Semaforo in Java implementato come nel libro a pag.282*/
/*
 * sychronized: realizza la mutua esclusione
 */

import com.GUI.TechnicalComponents.StatusKeeper;
import com.GUI.TechnicalComponents.StatusKeeperManager;
import com.GUI.StatusKeeperTypes;
import com.GUI.UI.Actuators.Actuator;
import com.GUI.UI.Actuators.ActuatorManager;
import com.GUI.UI.GuiSliders.GUISlider;
import com.GUI.UI.GuiSliders.GUISliderManager;

public class ClockV1 {

	private String name;
	private int time;
	private Boolean verbose;
	private StatusKeeperManager statusKeepermanager;
	private StatusKeeper currentTimeStatus;

	private Actuator actuator;
	private GUISlider slider;

	private ActuatorManager actuatorManager;
	private GUISliderManager guiSliderManager;

	public void normalC(String name, int time, Boolean verbose, StatusKeeperManager statusKeepermanager, ClockTimerV1 clockTimerV1) {
		this.name = name;
		this.time = time;
		this.verbose = verbose;
		this.statusKeepermanager = statusKeepermanager;
		clockTimerV1.addClock(this);

		currentTimeStatus = new StatusKeeper("Time for " + name, name, String.valueOf(time), StatusKeeperTypes.CLOCK, statusKeepermanager);
	}


	public ClockV1(String name, int time, Boolean verbose, StatusKeeperManager statusKeepermanager, ClockTimerV1 clockTimerV1) {
		normalC(name, time, verbose, statusKeepermanager, clockTimerV1);
	}


	public ClockV1(String name, int time, Boolean verbose, StatusKeeperManager statusKeepermanager, ClockTimerV1 clockTimerV1, ActuatorManager actuatorManager, GUISliderManager guiSliderManager) {
		this.actuatorManager = actuatorManager;
		this.guiSliderManager = guiSliderManager;
		new ClockV1(name, time, verbose, statusKeepermanager, clockTimerV1);
	}

	public void addSliderAndActuator(Actuator actuator, GUISlider slider){
		this.actuator = actuator;
		this.slider = slider;
	}

	public String getName() {
		return name;
	}

	public int getTime() {
		return time;
	}




	synchronized public void waitExactClockTime(int requirement) {
		while(requirement > time) {
			try {
				wait(); //Sospende l'esecuzione del thread e lo mette in una lista d'attesa
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}

	public void sleepTicks(int ticks){
		this.waitExactClockTime(time + ticks);
	}

	public void waitTicks(int ticks){
		this.waitExactClockTime(time + ticks);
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
