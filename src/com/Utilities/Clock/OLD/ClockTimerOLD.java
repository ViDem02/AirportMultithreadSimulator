package com.Utilities.Clock.OLD;

import java.util.ArrayList;

public class ClockTimerOLD implements Runnable{

    private ArrayList<ClockOLD> clocks = new ArrayList<>();
    private int interval;
    private boolean hasStarted = false;

    public ClockTimerOLD(int interval) {
        this.interval = interval;
    }


    public int getInterval() {
        return interval;
    }

    public void setInterval(int interval) {
        this.interval = interval;
    }

    public void addClock(ClockOLD clock){
        if (!hasStarted) {
            clocks.add(clock);
        }else{
            System.out.println("The clock timer has already started and clock " + clock.getName() + " cannot be added");
        }
    }

    @Override
    public void run() {
        hasStarted = true;
        while(true){
            try {
                Thread.sleep(interval);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            for (ClockOLD clock : clocks){
                clock.ExecuteTick();
            }
        }
    }
}