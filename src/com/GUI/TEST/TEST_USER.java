package com.GUI.TEST;

public class TEST_USER implements Runnable{

    ClockGUI sem;
    int timeToStart;

    public TEST_USER(ClockGUI sem, int timeToStart) {
        this.sem = sem;
        this.timeToStart = timeToStart;
    }

    public TEST_USER(ClockGUI sem) {
        this.sem = sem;
    }

    @Override
    public void run() {
        System.out.println("Io user sono partito!");
        sem.waitClockTime(timeToStart);
        System.out.println("Ciao, sono partito at time = " + timeToStart);
    }
}