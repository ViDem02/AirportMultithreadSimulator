package com.GUI.UI.VisualContainerMonitor;

import com.GUI.SharedVariables.GuiKept;
import com.GUI.TechnicalComponents.Control;
import com.GUI.TechnicalComponents.StatusKeeperManager;
import com.GUI.UI.Masks.Mask;
import com.GUI.UI.Masks.MaskManager;
import com.GUI.UI.VisualContainerMonitor.CustomIndicator;
import com.Passengers.Passenger;
import com.Passengers.StandardLocations;
import com.Utilities.Containers.PassengerContainer;
import com.Utilities.IDs.Id;
import com.Utilities.IDs.IdAuthors;
import com.Utilities.IDs.IdPrefixes;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.text.DefaultStyledDocument;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.concurrent.Flow;


public class VisualContainerMonitor extends ArrayList<CustomIndicator> {


    JFrame f;

    final int BOTTOM_PADDING = 50;
    final int LEFT_PADDING = 0;
    final int RIGHT_PADDING = 50;
    final int TOP_PADDING = 0;

    GridLayout gridLayout;

    final String BUTTON_TEXT = "BUTTON ";

    JSpinner spinner;

    private GuiKept<Integer> current;
    private GuiKept<Integer> max;

    int value = -1;
    int prevWidth = -1;
    int prevHeight = -1;

    JScrollPane scrollPane;


    PassengerContainer passengerContainer;


    public VisualContainerMonitor(int max, PassengerContainer passengers) {
        this.current = new GuiKept<>(passengers.size());
        this.max = new GuiKept<>(max);
        this.passengerContainer = passengers;


        for (int i = 0; i < max; i++){
            this.add(new CustomIndicator(false));
        }

        int columns = 30;
        int rows = this.size() / columns;

        gridLayout = new GridLayout(rows, columns);

        update();

    }


    public void update(){
        this.current.set(passengerContainer.size());
        System.out.println("Passenger size = " + passengerContainer.size() + " passenger current = " + this.current.get() + "passenger container to string = " + passengerContainer.toString());

        if (current.get() > max.get()) current = max;

        for (int i = 0; i < current.get(); i++){
            this.get(i).setSelected(true);
            this.get(i).setPassenger(this.passengerContainer.get(i));
        }
        for (int i = current.get(); i < max.get(); i++){
            this.get(i).setSelected(false);
            this.get(i).removePassenger();
        }
    }

    public void updateDimentions(){
        this.gridLayout.setColumns((int)spinner.getValue());
        this.gridLayout.setRows( this.size() / (int)spinner.getValue());
        prevHeight = scrollPane.getHeight();
        value = (int)spinner.getValue();
        f.setVisible(false);
        generateGUI();
        System.out.println("ENLARGE");
        f.repaint();
    }

    public GuiKept<Integer> getCurrent() {
        return current;
    }

    public GuiKept<Integer> getMax() {
        return max;
    }

    public void generateGUI(){
        update();

        f = new JFrame("CONTROL MANGER");
        JFrame.setDefaultLookAndFeelDecorated(true);
        f.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                Dimension dimension = e.getComponent().getSize();
                scrollPane.setPreferredSize(dimension);
                f.repaint();
            }
        });
        f.setLocation(0, 600);

        JPanel general = new JPanel();
        scrollPane = new JScrollPane(general);

        int width = this.get(0).getWidth()*value;
        if (prevHeight != -1) scrollPane.setPreferredSize(new Dimension(width, prevHeight));

        JPanel panel = new JPanel(gridLayout);
        JPanel controls = new JPanel();
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        general.setLayout(new BoxLayout(general, BoxLayout.Y_AXIS));

        for(int i = 0; i < this.size(); i++){
            panel.add(this.get(i));
        }

        SpinnerModel spinnerModel = new SpinnerNumberModel(30, 3, 40, 1);
        if (value != -1) spinnerModel.setValue(value);
        spinner = new JSpinner(spinnerModel);
        spinner.setBounds(50, 80, 70, 100);
        spinner.setBackground(new Color(100,100,100));
        spinner.addChangeListener(e -> {
            updateDimentions();
        });
        controls.add(spinner);

        controls.add(new JLabel("Current: "));
        JTextArea currentLabel = new JTextArea(1, 4);
        current.addJTextAreas(currentLabel);
        currentLabel.setText(String.valueOf(current.get()));
        controls.add(currentLabel);

        controls.add(new JLabel("Max: "));
        JTextArea maxLabel = new JTextArea(1, 4);
        max.addJTextAreas(maxLabel);
        maxLabel.setText(String.valueOf(max.get()));
        controls.add(maxLabel);


        general.add(panel);
        general.add(controls);
        f.add(scrollPane);
        f.setLayout(new FlowLayout());
        //setting grid layout of 3 rows and 3 columns
        f.pack();
        f.setVisible(true);
    }




    public static void main(String[] args) {

        MaskManager<Mask> maskMaskManager = new MaskManager<>();

        PassengerContainer passengers = new PassengerContainer("CIAOCIAO");
        for (int i = 0; i < 100; i++){
            passengers.add(new Passenger("pass", new Id(IdPrefixes.PSGR, IdAuthors.TEST_AUTH, i), "visual", StandardLocations.DALLAS, maskMaskManager));
        }


        VisualContainerMonitor statMan = new VisualContainerMonitor(270, passengers);
        statMan.generateGUI();
        passengers.addVisualContainerMonitor(statMan);
        passengers.take(33);
        //Wall of confusion

    }


}
