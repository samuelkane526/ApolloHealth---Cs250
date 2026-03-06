package final_project;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class Login extends JFrame {
    private JTextField userField;
    private JPasswordField passField;

    public Login() {
        setTitle("Kanes Kilobytes - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(350, 450);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(new EmptyBorder(30, 30, 30, 30));

        JLabel title = new JLabel("Medical Portal");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new BoxLayout(inputPanel, BoxLayout.Y_AXIS));
        inputPanel.setOpaque(false);
        inputPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        userField = new JTextField();
        userField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        userField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        passField = new JPasswordField();
        passField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        passField.setAlignmentX(Component.LEFT_ALIGNMENT);

        inputPanel.add(userLabel);
        inputPanel.add(userField);
        inputPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        inputPanel.add(passLabel);
        inputPanel.add(passField);

        JButton loginBtn = new JButton("Login");
        JButton createBtn = new JButton("Create Account");
        JButton exitBtn = new JButton("Exit");

        Dimension buttonSize = new Dimension(150, 30);
        loginBtn.setMaximumSize(buttonSize);
        createBtn.setMaximumSize(buttonSize);
        exitBtn.setMaximumSize(buttonSize);

        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        createBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        exitBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        mainPanel.add(title);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        mainPanel.add(inputPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        mainPanel.add(loginBtn);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        mainPanel.add(createBtn);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        mainPanel.add(exitBtn);

        loginBtn.addActionListener(e -> handleLogin());
        createBtn.addActionListener(e -> new CreateAccount(this, false).setVisible(true));
        exitBtn.addActionListener(e -> System.exit(0));

        add(mainPanel);
    }

    private void handleLogin() {
        String user = userField.getText();
        String pass = new String(passField.getPassword());

        if (user.equals("admin") && pass.equals("abc123")) { //Temp for testing, I know its bad security.
            new MainDashboard("admin", "System Admin").setVisible(true);
            this.dispose();
            return;
        }

        if (JsonHandler.checkLogin(user, pass, "doctor")) {
            new MainDashboard("doctor", user).setVisible(true);
            this.dispose();
        } else if (JsonHandler.checkLogin(user, pass, "patient")) {
            new MainDashboard("patient", user).setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid credentials.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Login().setVisible(true));
    }
}