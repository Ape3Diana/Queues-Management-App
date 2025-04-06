package GUI;

import javax.swing.*;
import java.awt.*;

public class SimulationFrame extends JFrame{
    private JTextArea logArea;

    public SimulationFrame() {
        setTitle("Simulation Log");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(logArea);
        add(scrollPane, BorderLayout.CENTER);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void appendLog(String message) {
        logArea.append(message);
    }
}
