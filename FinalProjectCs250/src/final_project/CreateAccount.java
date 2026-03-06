package final_project;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class CreateAccount extends JDialog {
    private JTextField nameField, userField, specialtyField;
    private JPasswordField passField, confirmPassField;
    private JComboBox<UserType> roleSelector;
    private JPanel doctorExtraFields;
    private boolean isAdminCreating;

    public enum UserType { PATIENT, DOCTOR }

    public CreateAccount(JFrame parent, boolean isAdmin) {
        super(parent, "Create Account", true);
        this.isAdminCreating = isAdmin;
        
        setSize(400, isAdmin ? 450 : 350);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        nameField = addField(formPanel, "Full Name:");
        userField = addField(formPanel, "Username:");
        passField = addPasswordField(formPanel, "Password:");
        confirmPassField = addPasswordField(formPanel, "Confirm Password:");

        if (isAdminCreating) {
            formPanel.add(new JLabel("Account Type:"));
            roleSelector = new JComboBox<>(UserType.values());
            formPanel.add(roleSelector);
            formPanel.add(Box.createRigidArea(new Dimension(0, 10)));

            doctorExtraFields = new JPanel(new GridLayout(2, 1));
            doctorExtraFields.add(new JLabel("Medical Specialty:"));
            specialtyField = new JTextField();
            doctorExtraFields.add(specialtyField);
            doctorExtraFields.setVisible(false);
            
            roleSelector.addActionListener(e -> {
                boolean isDoc = roleSelector.getSelectedItem() == UserType.DOCTOR;
                doctorExtraFields.setVisible(isDoc);
                revalidate();
                repaint();
            });
            
            formPanel.add(doctorExtraFields);
        }

        add(formPanel, BorderLayout.CENTER);

        JPanel buttonPane = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton createBtn = new JButton("Create Account");
        JButton cancelBtn = new JButton("Cancel");

        createBtn.addActionListener(e -> handleCreation());
        cancelBtn.addActionListener(e -> dispose());

        buttonPane.add(createBtn);
        buttonPane.add(cancelBtn);
        add(buttonPane, BorderLayout.SOUTH);
    }

    private void handleCreation() {
        String name = nameField.getText();
        String user = userField.getText();
        String pass = new String(passField.getPassword());
        String confirm = new String(confirmPassField.getPassword());
        UserType selectedRole = isAdminCreating ? (UserType) roleSelector.getSelectedItem() : UserType.PATIENT;

        if (name.isEmpty() || user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.");
            return;
        }

        if (!pass.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.");
            return;
        }

        String specialty = (selectedRole == UserType.DOCTOR && specialtyField != null) ? specialtyField.getText() : "N/A";

        saveUserToJson(name, user, pass, selectedRole, specialty);
        JOptionPane.showMessageDialog(this, selectedRole + " account created successfully for " + name);
        dispose();
    }

    private void saveUserToJson(String name, String user, String pass, UserType role, String spec) {
        String jsonKey = (role == UserType.DOCTOR) ? "doctor" : "patient";
        JsonHandler.addUser(jsonKey, name, user, pass, spec);
    }

    private JTextField addField(JPanel p, String label) {
        p.add(new JLabel(label));
        JTextField tf = new JTextField();
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        p.add(tf);
        p.add(Box.createRigidArea(new Dimension(0, 5)));
        return tf;
    }

    private JPasswordField addPasswordField(JPanel p, String label) {
        p.add(new JLabel(label));
        JPasswordField pf = new JPasswordField();
        pf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        p.add(pf);
        p.add(Box.createRigidArea(new Dimension(0, 5)));
        return pf;
    }
}