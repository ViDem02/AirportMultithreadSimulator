package com;


import com.Airport.Airplanes.AirplaneManager.AirplaneManager;
import com.Airport.Infrastructure.InfrastructureManager.InfrastructureManager;
import com.Airport.Infrastructure.Structures.Terminal.Terminal;
import com.Airport.Tower.Tower;
import com.GUI.UI.Actuators.ActuatorManager;
import com.GUI.UI.GuiSliders.GUISliderManager;
import com.GUI.UI.Masks.Mask;
import com.GUI.UI.Masks.MaskManager;
import com.GUI.UI.SCP.SCPWindow;
import com.Passengers.PassengerManager;
import com.Utilities.Clock.V2.ClockTimerV2;
import com.Utilities.Clock.V2.ClockV2;
import com.Utilities.Statistics.SimulationStatistics;

public class Main {
    public static void main(String[] args) {

        MaskManager<Mask> maskMaskManager = new MaskManager<>();
        GUISliderManager guiSliders = new GUISliderManager();
        ActuatorManager actuatorManager = new ActuatorManager();

        ClockTimerV2 clockTimerV2 = new ClockTimerV2("GENERAL CLOCK", actuatorManager, guiSliders);
        ClockV2 clockV2 = new ClockV2("GENERAL CLOCK", 0, clockTimerV2);
        SimulationStatistics statistics = new SimulationStatistics(
                com.Utilities.Files.FileManager.getGeneralFile().getFlightScheduleOptions().length);


        PassengerManager passengerManager = new PassengerManager(maskMaskManager);
        Terminal terminal = new Terminal(passengerManager);
        InfrastructureManager infrastructureManager = new InfrastructureManager(clockV2, terminal, passengerManager, maskMaskManager, guiSliders, actuatorManager);
        Tower tower = new Tower(infrastructureManager, clockV2, maskMaskManager, guiSliders, actuatorManager, statistics);

        AirplaneManager airplanes = new AirplaneManager(clockV2, tower, infrastructureManager, maskMaskManager, actuatorManager, guiSliders, statistics);
        airplanes.startAll();

        SCPWindow scpWindow = new SCPWindow(clockV2, guiSliders, actuatorManager, maskMaskManager);
        scpWindow.generateGUI();
    }
}
