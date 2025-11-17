package com.Utilities.Bootstrapper;

import com.Airport.Airplanes.AirplaneManager.AirplaneManager;
import com.Airport.Infrastructure.InfrastructureManager.InfrastructureManager;
import com.GUI.TechnicalComponents.ControlManager;
import com.GUI.TechnicalComponents.RegulatorsManager;
import com.GUI.TechnicalComponents.StatusKeeperManager;
import com.GUI.UI.SCP.SCPWindow;
import com.Utilities.Clock.OLD.ClockTimerV1;

import java.util.ArrayList;

public class Bootstrapper {


    public static void SCPbootstrapper(SCPWindow scpWindow){
        scpWindow.generateGUI();
    }


    public static void infrastructureBootstrap(StatusKeeperManager statusKeeperManager, ControlManager controlManager, RegulatorsManager regulatorsManager, ClockTimerV1 clockTimerV1, InfrastructureManager infrastructureManager){
        ArrayList<Runnable> threads = new ArrayList<>();
        threads.addAll(infrastructureManager.getGates());
        threads.addAll(infrastructureManager.getRunways());
        standardBootstap(statusKeeperManager, controlManager, regulatorsManager, clockTimerV1, threads);
    }

    public static void infrastructureBootstrap(StatusKeeperManager statusKeeperManager, ControlManager controlManager, RegulatorsManager regulatorsManager, ClockTimerV1 clockTimerV1, InfrastructureManager infrastructureManager, AirplaneManager airplaneManager){
        ArrayList<Runnable> threads = new ArrayList<>();
        threads.addAll(infrastructureManager.getGates());
        threads.addAll(infrastructureManager.getRunways());
        airplaneManager.startAll();
        standardBootstap(statusKeeperManager, controlManager, regulatorsManager, clockTimerV1, threads);
    }

    public static void standardBootstap(StatusKeeperManager statusKeeperManager, ControlManager controlManager, RegulatorsManager regulatorsManager, ClockTimerV1 clockTimerV1, ArrayList<Runnable> threadsToBeStarted){
        statusKeeperManager.generateGUI();
        controlManager.generateGUI();
        try {
            regulatorsManager.generateGUI();
        } catch (Exception e) {
            e.printStackTrace();
        }
        threadsToBeStarted.add(clockTimerV1);
        for (Runnable o : threadsToBeStarted){
            Thread t = new Thread(o);
            t.start();
        }
    }
}
