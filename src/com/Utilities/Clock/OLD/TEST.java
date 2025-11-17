package com.Utilities.Clock.OLD;

public class TEST {
    public static void main(String[] args) throws InterruptedException {

        ClockTimerOLD clockTimer = new ClockTimerOLD(1000);
        Thread clockTimerThread= new Thread(clockTimer);

        ClockOLD clock1 = new ClockOLD("clock1", 0, true, clockTimer);
        ClockOLD clock2 = new ClockOLD("clock2", 5, true, clockTimer);


        clockTimerThread.start();
        

        Thread user1 = new Thread(new TEST_USER(clock1, 10));
        Thread user2 = new Thread(new TEST_USER(clock2, 20));
        //Thread increase1 = new Thread(new IncreaseTime(sem));


        user1.start();
        user2.start();


    }
}
