package GUI;

import BusinessLogic.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class OptionsFrame extends JFrame{
    private JTextField numClientsField, numServersField, simTimeField;
    private JTextField minArrivalField, maxArrivalField;
    private JTextField minServiceField, maxServiceField;
    private JTextField maxClientsPerServerField;
    private JComboBox<String> strategyBox;
    private JButton startButton;

    public OptionsFrame() {
        setTitle("Simulation Options");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(10, 2));

        add(new JLabel("Number of Clients:"));
        numClientsField = new JTextField();
        add(numClientsField);

        add(new JLabel("Number of Servers:"));
        numServersField = new JTextField();
        add(numServersField);

        add(new JLabel("Simulation Time:"));
        simTimeField = new JTextField();
        add(simTimeField);

        add(new JLabel("Min Arrival Time:"));
        minArrivalField = new JTextField();
        add(minArrivalField);

        add(new JLabel("Max Arrival Time:"));
        maxArrivalField = new JTextField();
        add(maxArrivalField);

        add(new JLabel("Min Service Time:"));
        minServiceField = new JTextField();
        add(minServiceField);

        add(new JLabel("Max Service Time:"));
        maxServiceField = new JTextField();
        add(maxServiceField);

        add(new JLabel("Max Clients per Server:"));
        maxClientsPerServerField = new JTextField();
        add(maxClientsPerServerField);

        add(new JLabel("Strategy:"));
        strategyBox = new JComboBox<>(new String[]{"SHORTEST_TIME", "SHORTEST_QUEUE"});
        add(strategyBox);

        startButton = new JButton("Start Simulation");
        add(startButton);

        startButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                startSimulation();
            }
        });

        setVisible(true);
    }

    public int getNumClients() {
        return Integer.parseInt(numClientsField.getText());
    }

    public int getNumServers() {
        return Integer.parseInt(numServersField.getText());
    }

    public int getSimTime() {
        return Integer.parseInt(simTimeField.getText());
    }

    public int getMinArrivalTime() {
        return Integer.parseInt(minArrivalField.getText());
    }

    public int getMaxArrivalTime() {
        return Integer.parseInt(maxArrivalField.getText());
    }

    public int getMinServiceTime() {
        return Integer.parseInt(minServiceField.getText());
    }

    public int getMaxServiceTime() {
        return Integer.parseInt(maxServiceField.getText());
    }

    public int getMaxClientsPerServer() {
        return Integer.parseInt(maxClientsPerServerField.getText());
    }

    public String getSelectionPolicy() {
        return (String) strategyBox.getSelectedItem();
    }

    public void startSimulation() {
        SimulationManager gen = new SimulationManager(this);
        Thread t = new Thread(gen);
        t.start();
        dispose();
    }


}
