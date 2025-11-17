package com.Utilities.Clock.V2;


/*Semaforo in Java implementato come nel libro a pag.282*/
/*
 * sychronized: realizza la mutua esclusione
 */

import com.GUI.SharedVariables.GuiKept;
import com.GUI.StatusKeeperTypes;
import com.GUI.TechnicalComponents.StatusKeeper;
import com.GUI.TechnicalComponents.StatusKeeperManager;
import com.GUI.UI.Actuators.Actuator;
import com.GUI.UI.Actuators.ActuatorManager;
import com.GUI.UI.GuiSliders.GUISlider;
import com.GUI.UI.GuiSliders.GUISliderManager;
import com.Utilities.Clock.V2.ClockTimerV2;

public class ClockV2 {

	private String name;
	private GuiKept<Integer> time;
	
	private Actuator actuator;
	private GUISlider slider;





	public ClockV2(String name, int time, ClockTimerV2 clockTimerV2) {
		this.name = name;
		this.time = new GuiKept<Integer>(time);
		clockTimerV2.addClock(this);

	}
	
	public void addSliderAndActuator(Actuator actuator, GUISlider slider){
		this.actuator = actuator;
		this.slider = slider;
	}

	public Actuator getActuator() {
		return actuator;
	}

	public GUISlider getSlider() {
		return slider;
	}

	public GuiKept<Integer> getGuiKeptTime(){
		return time;
	}

	public String getName() {
		return name;
	}

	public int getTime() {
		return time.get();
	}

	/*
	 * synchronized utilizzato come modificatore di un metodo mette tutte le righe del metodo in mutua esclusione
	 */
	synchronized public void waitExactClockTime(int requirement) {
		while(requirement > time.get()) {
			try {
				wait(); //Sospende l'esecuzione del thread e lo mette in una lista d'attesa
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}

	public void sleepTicks(int ticks){
		waitTicks(ticks);
	}

	public void waitTicks(int ticks){
		this.waitExactClockTime(time.get() + ticks);
	}

	public void ExecuteTick() {
		synchronized (this){ // secondo esempio di utilizzo di synchronized: definisco all'interno la sezione critica
			time.set(time.get()+1);
			notify(); //notifica ai thread che il primo della lista di attesa ora pu� essere eseguito
		}
	}
}
