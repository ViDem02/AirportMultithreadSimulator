package com.GUI.TEST;

import com.GUI.TechnicalComponents.ControlManager;
import com.GUI.TechnicalComponents.RegulatorsManager;
import com.GUI.TechnicalComponents.StatusKeeperManager;

import java.util.ArrayList;

public class TEST {
    public static void main(String[] args) throws InterruptedException {

        final int ELEMENTS = 9;


        RegulatorsManager regulatorsManager = new RegulatorsManager();
        StatusKeeperManager statusKeepermanager = new StatusKeeperManager();
        ControlManager controlManager = new ControlManager();

        ArrayList<ClockTimerGUI> clockTimers = new ArrayList<>();
        ArrayList<Thread> clockThreads = new ArrayList<>();
        ArrayList<ClockGUI> clocks = new ArrayList<>();

        for (int i = 0; i < ELEMENTS; i++){
            ClockTimerGUI clockTimer = new ClockTimerGUI(regulatorsManager, controlManager, "Clock Timer " + i);
            Thread clockTimerThread= new Thread(clockTimer);
            ClockGUI clock = new ClockGUI("clock " + i, 0, true, statusKeepermanager);
            clocks.add(clock);
            clockTimer.addClock(clock);
            clockTimerThread.start();
        }

        /*ClockTimer clockTimer1 = new ClockTimer(regulatorsManager);
        ClockTimer clockTimer2 = new ClockTimer(regulatorsManager);

        Thread clockTimerThread1= new Thread(clockTimer1);
        Thread clockTimerThread2= new Thread(clockTimer2);

        Clock clock1 = new Clock("clock1", 0, true, statusKeepermanager);
        Clock clock2 = new Clock("clock2", 5, false, statusKeepermanager);

        clockTimer1.addClock(clock1);
        clockTimer2.addClock(clock2);

        clockTimerThread1.start();
        clockTimerThread2.start();
        */
        for(int i = 0; i < clocks.size(); i++){
            Thread user = new Thread(new TEST_USER(clocks.get(i), 10*i));
            user.start();
        }


        //Thread increase1 = new Thread(new IncreaseTime(sem));

        try {
            regulatorsManager.generateGUI();
        } catch (Exception e) {
            e.printStackTrace();
        }
        controlManager.generateGUI();
        statusKeepermanager.generateGUI();




    }
}
