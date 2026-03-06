package final_project;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.util.List;

public class MessagePanel extends JPanel {
    private DefaultListModel<String> inboxModel;
    private JList<String> inbox;
    private JTextArea display;
    private JTextField recipientField;
    private JTextField inputField;
    private String currentUser;

    public MessagePanel(String username) {
        this.currentUser = username;
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(10, 10, 10, 10));

        inboxModel = new DefaultListModel<>();
        inbox = new JList<>(inboxModel);
        refreshMessages();

        display = new JTextArea("Select a message...");
        display.setEditable(false);

        JPanel composePanel = new JPanel(new GridLayout(3, 1));
        recipientField = new JTextField();
        inputField = new JTextField();
        JButton sendBtn = new JButton("Send Message");
        
        composePanel.add(new JLabel("To (Username):"));
        composePanel.add(recipientField);
        composePanel.add(inputField);
        composePanel.add(sendBtn);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.add(new JScrollPane(display), BorderLayout.CENTER);
        
        JButton deleteBtn = new JButton("Delete Selected Message");
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(deleteBtn);
        actions.add(sendBtn);
        
        rightPanel.add(composePanel, BorderLayout.NORTH);
        rightPanel.add(actions, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(inbox), rightPanel);
        splitPane.setDividerLocation(200);
        add(splitPane, BorderLayout.CENTER);

        inbox.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && inbox.getSelectedValue() != null) {
                display.setText(inbox.getSelectedValue());
            }
        });

        sendBtn.addActionListener(e -> {
            JsonHandler.sendMessage(currentUser, recipientField.getText(), inputField.getText());
            inputField.setText("");
            refreshMessages();
        });

        deleteBtn.addActionListener(e -> {
            String selected = inbox.getSelectedValue();
            if (selected != null) {
                JsonHandler.softDeleteMessage(currentUser, selected);
                refreshMessages();
                display.setText("");
            }
        });
    }

    private void refreshMessages() {
        inboxModel.clear();
        List<String> msgs = JsonHandler.getMessages(currentUser);
        for (String m : msgs) {
            inboxModel.addElement(m);
        }
    }
}