package com.GUI.UI.Masks;

import com.Utilities.IDs.Id;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;

public class MuskWindow<T> {

    private JPanel maskContent;
    private MaskManager<T> maskManager;

    JComboBox<String> namesComboBox = new JComboBox<>();
    JComboBox<Integer> indexesComboBox = new JComboBox<>();
    JComboBox<Id> idComboBox = new JComboBox<>();

    private MaskTypes type;


    boolean working = false;
    boolean changedName = false;

    ItemListener namesComboItemListener = evt -> {
        if (evt.getStateChange() == ItemEvent.SELECTED) {
            try {
                if (!working) {
                    reIndexList();
                    updateGUI();
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    };

    ItemListener indexesComboBoxListener = evt -> {
        if (evt.getStateChange() == ItemEvent.SELECTED) {
            try {
                if (!working) {
                    updateGUI();
                };
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    };

    ItemListener idEventListner = evt -> {
        if (evt.getStateChange() == ItemEvent.SELECTED) {
            try {
                if (!working) {
                    setNameAndIndexById();
                };
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    };



    public MuskWindow(MaskManager<T> maskManager, MaskTypes type) {
        this.maskManager = maskManager;
        this.type = type;
    }

    public void setNameAndIndexById(){
        Id id = (Id)idComboBox.getSelectedItem();
        for (Mask m : maskManager){
            if (m.getId() == id){
                namesComboBox.setSelectedItem(m.getName());
                reIndexList();
                indexesComboBox.setSelectedItem(m.getIndex());
            }
        }
    }

    public void reIndexList(){
        working = true;
        indexesComboBox.removeAllItems();
        for (Mask m : maskManager){
            if (m.getName().equals((String) namesComboBox.getSelectedItem())){
                indexesComboBox.addItem(m.getIndex());
            }
        }
        working = false;
    }

    public void updateGUI(Mask mask) throws Exception {
        if (mask == null) throw new Exception("Requested non existent Mask! name = " + namesComboBox.getSelectedItem() + " index = " + indexesComboBox.getSelectedItem());
        System.out.println("Requested name = " + namesComboBox.getSelectedItem() + " index = " + indexesComboBox.getSelectedItem());





        maskContent.removeAll();
        maskContent.add(mask.getGuiMask());
        maskContent.revalidate();
        maskContent.repaint();
    }

    public void updateGUI(String name, int index) throws Exception {
        Mask mask = null;
        for (Mask m : maskManager){
            if (m.getName().equals(name) && m.getIndex() == index) mask = m;
        }
        updateGUI(mask);
    }



    public void updateGUI() throws Exception {
        Mask mask = null;
        for (Mask m : maskManager){
            if (m.getName().equals((String) namesComboBox.getSelectedItem()) && m.getIndex() == (int)indexesComboBox.getSelectedItem()) mask = m;
        }
        if (mask == null) throw new Exception("null for nam" );
        idComboBox.setSelectedItem(mask.getId());
        updateGUI(mask);
    }

    public JPanel getSelector(){

        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        if (maskManager.size() == 0 ) return new JPanel();

        JPanel conGridlia = new JPanel(new GridLayout(1, 2));
        JPanel lungo = new JPanel();



        for (Mask m : maskManager){
            if (m.getIndex() == 0) {
                namesComboBox.addItem(m.getName());
            }
            idComboBox.addItem(m.getId());
        }
        reIndexList();


        conGridlia.add(namesComboBox);
        conGridlia.add(indexesComboBox);
        lungo.add(idComboBox);

        namesComboBox.addItemListener(namesComboItemListener);
        indexesComboBox.addItemListener(indexesComboBoxListener);
        idComboBox.addItemListener(idEventListner);

        maskContent = new JPanel();
        maskContent.add(maskManager.get(0).getGuiMask());

        p.add(conGridlia);
        p.add(lungo);
        p.add(maskContent);

        return p;
    }

    public static void generateGUI(MaskTypes maskTypes, MaskManager masks){
        System.out.println("CLICKED!");
        JFrame f = new JFrame("Text Field Examples");
        JFrame.setDefaultLookAndFeelDecorated(true);
        f.getContentPane().setLayout(new FlowLayout());

        masks = masks.createSpecificManager(maskTypes);
        f.getContentPane().add(new MuskWindow(masks, maskTypes).getSelector());

        f.pack();
        f.setVisible(true);
    }



    public static void main(String[] args) {


    }

}
