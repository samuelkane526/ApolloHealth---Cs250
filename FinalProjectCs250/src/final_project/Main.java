package final_project;

import javax.swing.SwingUtilities;
import java.io.File;
import java.io.FileWriter;

public class Main {
    public static void main(String[] args) {
        // only if JSON file if it doesnt exist
        File file = new File("data.json");
        if (!file.exists()) {
            try (FileWriter writer = new FileWriter(file)) {
                writer.write("{\"doctor\":[], \"patient\":[], \"admin\":{\"user\":\"admin\",\"pass\":\"abc123\"}}");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // Launch the UI
        SwingUtilities.invokeLater(() -> {
            new Login().setVisible(true);
        });
    }
}