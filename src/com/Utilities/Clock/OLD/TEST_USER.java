package com.Utilities.Clock.OLD;

public class TEST_USER implements Runnable{

    ClockOLD sem;
    int timeToStart;

    public TEST_USER(ClockOLD sem, int timeToStart) {
        this.sem = sem;
        this.timeToStart = timeToStart;
    }

    public TEST_USER(ClockOLD sem) {
        this.sem = sem;
    }

    @Override
    public void run() {
        System.out.println("Io user sono partito!");
        sem.waitClockTime(timeToStart);
        System.out.println("Ciao, sono partito at time = " + timeToStart);
    }
}