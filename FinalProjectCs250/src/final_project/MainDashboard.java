package final_project;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.util.List;

public class MainDashboard extends JFrame {
    private String role;
    private String userName;

    public MainDashboard(String userRole, String userName) {
        this.role = userRole.toLowerCase();
        this.userName = userName;
        setTitle("Kanes Kilobytes - " + role.toUpperCase() + " Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout());

        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setBorder(new EmptyBorder(10, 20, 10, 20));
        topHeader.setBackground(Color.WHITE);
        
        JLabel logo = new JLabel("Home | " + role.toUpperCase());
        JLabel userInfo = new JLabel(userName + " | ");
        JButton logoutBtn = new JButton("Logout");
        
        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightHeader.setOpaque(false);
        rightHeader.add(userInfo);
        rightHeader.add(logoutBtn);
        
        topHeader.add(logo, BorderLayout.WEST);
        topHeader.add(rightHeader, BorderLayout.EAST);
        add(topHeader, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        
        if (role.equals("patient")) {
            tabs.addTab("Messages", new MessagePanel(userName));
            tabs.addTab("Appointments", createPatientAppointmentPanel());
        } else if (role.equals("doctor")) {
            tabs.addTab("Messages", new MessagePanel(userName));
            tabs.addTab("My Schedule", createDoctorSchedulePanel());
            tabs.addTab("Patients", createListPanel("All Patients", "View"));
        } else if (role.equals("admin")) {
            tabs.addTab("Manage Doctors", createListPanel("Doctors", "Delete"));
            tabs.addTab("Manage Patients", createListPanel("Patients", "Delete"));
        }

        add(tabs, BorderLayout.CENTER);
        
        logoutBtn.addActionListener(e -> {
            new Login().setVisible(true);
            dispose();
        });
    }

    private JPanel createPatientAppointmentPanel() {
        JPanel p = new JPanel(new BorderLayout());
        JButton newBtn = new JButton("New Appointment");
        newBtn.addActionListener(e -> new AppointmentManager().setVisible(true));
        
        DefaultListModel<String> model = new DefaultListModel<>();
        List<String> appts = JsonHandler.getPatientAppointments(userName);
        for(String s : appts) model.addElement(s);
        
        p.add(newBtn, BorderLayout.NORTH);
        p.add(new JScrollPane(new JList<>(model)), BorderLayout.CENTER);
        return p;
    }

    private JPanel createDoctorSchedulePanel() {
        JPanel p = new JPanel(new BorderLayout());
        DefaultListModel<String> model = new DefaultListModel<>();
        List<String> appts = JsonHandler.getDoctorAppointments(userName);
        for(String s : appts) model.addElement(s);
        
        p.add(new JLabel("Appointments for " + userName), BorderLayout.NORTH);
        p.add(new JScrollPane(new JList<>(model)), BorderLayout.CENTER);
        return p;
    }

    private JPanel createListPanel(String type, String action) {
        JPanel p = new JPanel(new BorderLayout());
        DefaultListModel<String> model = new DefaultListModel<>();
        List<String> names = JsonHandler.getAllNames(type.toLowerCase().contains("doctor") ? "doctor" : "patient");
        for(String n : names) model.addElement(n);
        
        p.add(new JLabel(type), BorderLayout.NORTH);
        p.add(new JScrollPane(new JList<>(model)), BorderLayout.CENTER);
        return p;
    }
}