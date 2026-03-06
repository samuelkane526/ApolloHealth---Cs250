package final_project;

import java.awt.*;
import javax.swing.*;

public class AppointmentManager extends JDialog {
    private CardLayout cl = new CardLayout();
    private JPanel container = new JPanel(cl);

    public AppointmentManager() {
        setTitle("Schedule Appointment");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setModal(true);

        JPanel p1 = new JPanel(new GridLayout(3, 1));
        p1.add(new JLabel("Step 1: Why are you visiting?"));
        p1.add(new JComboBox<>(new String[]{"Checkup", "Surgery", "Consult"}));
        JButton next1 = new JButton("Next: Choose Date");
        next1.addActionListener(e -> cl.show(container, "step2"));
        p1.add(next1);

        JPanel p2 = new JPanel(new BorderLayout());
        p2.add(new JLabel("Step 2: Select a Slot"), BorderLayout.NORTH);
        DefaultListModel<String> slots = new DefaultListModel<>();
        slots.addElement("2026-01-10 09:00 AM - Dr. Smith");
        slots.addElement("2026-01-10 11:00 AM - Dr. Doe");
        p2.add(new JScrollPane(new JList<>(slots)), BorderLayout.CENTER);
        
        JButton confirm = new JButton("Confirm Appointment");
        confirm.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Appointment Scheduled!");
            dispose();
        });
        p2.add(confirm, BorderLayout.SOUTH);

        container.add(p1, "step1");
        container.add(p2, "step2");
        add(container);
    }
}