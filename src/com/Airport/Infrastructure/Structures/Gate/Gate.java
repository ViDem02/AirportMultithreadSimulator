package com.Airport.Infrastructure.Structures.Gate;

import com.Airport.Infrastructure.Structures.Terminal.Terminal;
import com.GUI.SharedVariables.GuiKept;
import com.GUI.UI.Actuators.Actuator;
import com.GUI.UI.Actuators.ActuatorManager;
import com.GUI.UI.GuiSliders.GUISlider;
import com.GUI.UI.GuiSliders.GUISliderManager;
import com.GUI.UI.Masks.GateMask;
import com.GUI.UI.Masks.Mask;
import com.GUI.UI.Masks.MaskManager;
import com.GUI.UI.VisualContainerMonitor.VisualContainerMonitor;
import com.Utilities.Clock.V2.ClockV2;
import com.Utilities.IDs.Id;
import com.Utilities.Semaphore.BooleanSemaphore;
import com.Utilities.Semaphore.NonStandardBooleanSemaphore;
import com.Passengers.Passenger;
import com.Passengers.StandardLocations;
import com.Utilities.Containers.PassengerContainer;
import com.Passengers.PassengerManager;
import com.Utilities.Containers.BooleanKeptArrayList;

import java.util.ArrayList;

public class Gate implements Runnable {

    private final String NOBODY = "nobody";
    private final int TIME_RANGE = 10;

    private String name;
    private PassengerManager passengerManager;
    private GuiKept<String> currentUser = new GuiKept<>(NOBODY);
    private PassengerContainer passengers;
    private Terminal terminal;
    private ClockV2 sleepClock;
    private Id id;

    private int gateMax;


    private BooleanKeptArrayList<Passenger> boolKeptList = new BooleanKeptArrayList<>();
    private GuiKept<StandardLocations> requestedDestination = new GuiKept<>(StandardLocations.UNKNOWN_LOCATION);

    private GuiKept<GateOperations> gateOperation = new GuiKept<>(GateOperations.STOP);
    private BooleanSemaphore requestedOperation = new BooleanSemaphore(false);
    private NonStandardBooleanSemaphore isFreeSemaphore = new NonStandardBooleanSemaphore(true);


    private int maxNumber;

    private boolean assigned;

    private int allowedOperations = 0;

    private GUISlider slider;
    private Actuator actuator;

    public Gate(String name, PassengerManager passengerManager, int timeOfOperation, GUISliderManager sliders, ActuatorManager actuators, Terminal terminal, ClockV2 sleepClock, Id id, MaskManager<Mask> maskMaskManager, int max) {
        this.id = id;
        this.name = name;
        this.passengerManager = passengerManager;
        this.terminal = terminal;
        this.sleepClock = sleepClock;
        this.gateMax = max;

        int lowerValue = timeOfOperation - TIME_RANGE;
        if (lowerValue < 0) lowerValue = 1;


        this.passengers = new PassengerContainer("[GATE] " + name);
        VisualContainerMonitor monitor = new VisualContainerMonitor(max, passengers);

        slider = new GUISlider(name +  " TIMES OF OP", name, lowerValue, timeOfOperation+TIME_RANGE, timeOfOperation, sliders );
        actuator = new Actuator(name, name, true, actuators);

        maskMaskManager.add(new GateMask(name, id, this.gateOperation, currentUser, monitor, this.requestedDestination, slider, actuator));


        Thread thread = new Thread(this);
        thread.start();
    }

    public ArrayList<Passenger> selectNumberOfPassengers(PassengerContainer source, int maxPasseggeri){
        ArrayList<Passenger> result = new ArrayList<>();

        int max = source.size();
        if (max > maxPasseggeri) max = maxPasseggeri;
        if (max > gateMax) max = gateMax;
        for (int i = 0; i < max; i++){
            result.add(source.take(i));
            max--;
            i--;
        }
        while(source.size() > 0){
            Passenger p = source.take(source.size()-1);
            p.setLocation("REJECTED from " + name + " DEST:" + p.getDestination());
        }
        return result;
    }


    @Override
    public void run() {
        while(true){
            requestedOperation.waitTrueAndSetFalse();

            PassengerContainer passengerContainer = new PassengerContainer(name+ " WAITING ZONE");

            actuator.waitTrue();

            switch(gateOperation.get()){
                case LOAD_INTO_TERMINAL:
                    passengerContainer.addAll(boolKeptList.rudeTake());
                    sleepClock.sleepTicks(slider.getValue());
                    for (Passenger p : passengerContainer){
                        terminal.add(p);
                    }
                    //terminal.transfer(passengerContainer);
                    System.out.println("DONE1");
                    break;
                case LOAD_INTO_PLANE:
                    passengerContainer.transfer(terminal.takePassengersByDestination(requestedDestination.get()));
                    sleepClock.sleepTicks(slider.getValue());
                    boolKeptList.addAll(selectNumberOfPassengers(passengerContainer, maxNumber));
                    System.out.println("DONE2");
                    break;
                default:
                    System.out.println("The operation doesn't exist at all");
            }

            isFreeSemaphore.setState(true);
            gateOperation.set(GateOperations.STOP);
        }
    }


    public BooleanKeptArrayList<Passenger> getBoolKeptList() {
        return boolKeptList;
    }

    public void assignToPlane(String airplaneName) throws Exception {
        if (!this.assigned){
            this.currentUser.set(airplaneName);
            assigned = true;
        }else{
            throw new Exception("Gate " + name + " already assigned!");
        }
    }

    public void revoke() throws Exception {
        if (assigned){
            this.assigned = false;
            this.currentUser.set(NOBODY);
        }else{
            throw new Exception("Gate " + name  + " not assigned!");
        }
    }

    public String getCurrentUser() {
        return currentUser.get();
    }

    public boolean isAssigned() {
        return assigned;
    }

    public void checkUser(Id planeId) throws Exception {
        if (!planeId.toString().equals(this.currentUser.get())) throw new Exception("Gate " + id.toString() + " is not assigned to " + planeId.toString());
    }

    public void checkOperations() throws Exception {
        if (allowedOperations == 0) throw new Exception("This element must be accessed via infrastructureManager: " + id.toString());
        allowedOperations--;
    }

    public void requestPassengerDrop(PassengerContainer passengers, Id planeId) throws Exception {
        checkOperations();
        checkUser(planeId);
        ArrayList<Passenger> p = passengers.takeAll("passenger drop");
        boolKeptList.rudeTake();
        boolKeptList.addAll(p);
        setRequest(GateOperations.LOAD_INTO_TERMINAL);
        isFreeSemaphore.waitState(true);
    }


    public PassengerContainer requestPassengersByDestination(StandardLocations destination, Id planeId, int maxNumber) throws Exception {
        this.maxNumber = maxNumber;
        checkOperations();
        checkUser(planeId);
        requestedDestination.set(destination);
        setRequest(GateOperations.LOAD_INTO_PLANE);
        isFreeSemaphore.waitState(true);
        PassengerContainer result = new PassengerContainer("Transfered from " + name);
        result.addAll(boolKeptList.rudeTake());
        return result;
    }

    public void setRequest(GateOperations gateOperation) throws Exception{
        isFreeSemaphore.waitState(true);
        isFreeSemaphore.setState(false);
        this.gateOperation.set(gateOperation);
        requestedOperation.setTrue();
    }


    public Id getId() {
        return this.id;
    }


    @Override
    public String toString() {
        return "Gate{" +
                "name='" + name + '\'' +
                ", regulatorValue=" + slider.getValue() +
                ", id=" + id +
                '}';
    }

    public int getAllowedOperations() {
        return allowedOperations;
    }

    public void setAllowedOperations(int allowedOperations) {
        this.allowedOperations = allowedOperations;
    }

    public String getName() {
        return this.name;
    }
}
