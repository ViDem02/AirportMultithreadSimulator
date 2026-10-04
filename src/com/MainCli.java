package com;

import com.Airport.Airplanes.AirplaneManager.AirplaneManager;
import com.Airport.Infrastructure.InfrastructureManager.InfrastructureManager;
import com.Airport.Infrastructure.Structures.Terminal.Terminal;
import com.Airport.Tower.Tower;
import com.GUI.UI.Actuators.ActuatorManager;
import com.GUI.UI.GuiSliders.GUISliderManager;
import com.GUI.UI.Masks.Mask;
import com.GUI.UI.Masks.MaskManager;
import com.Passengers.PassengerManager;
import com.Utilities.Clock.V2.ClockTimerV2;
import com.Utilities.Clock.V2.ClockV2;
import com.Utilities.Files.FileManager;
import com.Utilities.Statistics.SimulationStatistics;

public class MainCli {

    public static void main(String[] args) throws InterruptedException {
        System.setProperty("java.awt.headless", "true");
        int clockMilliseconds = readClockMilliseconds(args);

        MaskManager<Mask> masks = new MaskManager<>();
        GUISliderManager sliders = new GUISliderManager();
        ActuatorManager actuators = new ActuatorManager();

        ClockTimerV2 clockTimer = new ClockTimerV2("GENERAL CLOCK", actuators, sliders);
        clockTimer.setTickDelay(clockMilliseconds);
        ClockV2 clock = new ClockV2("GENERAL CLOCK", 0, clockTimer);
        clockTimer.setEnabled(true);
        SimulationStatistics statistics = new SimulationStatistics(
                FileManager.getGeneralFile().getFlightScheduleOptions().length);

        PassengerManager passengers = new PassengerManager(masks);
        Terminal terminal = new Terminal(passengers);
        InfrastructureManager infrastructure = new InfrastructureManager(
                clock, terminal, passengers, masks, sliders, actuators);
        Tower tower = new Tower(infrastructure, clock, masks, sliders, actuators, statistics);
        AirplaneManager airplanes = new AirplaneManager(
                clock, tower, infrastructure, masks, actuators, sliders, statistics);

        airplanes.startAll();
        airplanes.waitForCompletion();
        System.out.println(statistics.toCsv());
        System.exit(0);
    }

    private static int readClockMilliseconds(String[] args) {
        for (String arg : args) {
            if (arg.startsWith("--clock-ms=")) {
                return Integer.parseInt(arg.substring("--clock-ms=".length()));
            }
        }
        return 1000;
    }
}
