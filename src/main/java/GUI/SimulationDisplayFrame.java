package GUI;

import Model.Server;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class SimulationDisplayFrame extends JFrame {
    private JPanel serverPanel;

    public SimulationDisplayFrame(List<Server> servers) {
        setTitle("Graphic Simulation");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        serverPanel = new JPanel();
        serverPanel.setLayout(new BoxLayout(serverPanel, BoxLayout.Y_AXIS));

        for (int i = 0; i < servers.size(); i++) {
            JPanel queuePanel = new JPanel();
            queuePanel.setBorder(BorderFactory.createTitledBorder("Queue " + (i + 1)));
            queuePanel.setLayout(new FlowLayout(FlowLayout.LEFT));
            queuePanel.setName("QueuePanel_" + i);
            serverPanel.add(queuePanel);
        }

        JScrollPane scrollPane = new JScrollPane(serverPanel);
        add(scrollPane);

        setVisible(true);
    }

    public void updateQueues(List<Server> servers) {
        Component[] queuePanels = serverPanel.getComponents();

        for (int i = 0; i < servers.size(); i++) {
            JPanel queuePanel = (JPanel) queuePanels[i];
            queuePanel.removeAll();
            servers.get(i).getTasks();

            servers.get(i).getTasks();
            servers.get(i).getTasks();
            for (var task : servers.get(i).getTasks()) {
                JLabel label = new JLabel("(" + task.getID() + ", " + task.getArrivalTime() + ", " + task.getServiceTime() + ")");
                label.setOpaque(true);
                label.setBackground(Color.CYAN);
                label.setBorder(BorderFactory.createLineBorder(Color.BLACK));
                queuePanel.add(label);
            }
            queuePanel.revalidate();
            queuePanel.repaint();
        }
    }
}
