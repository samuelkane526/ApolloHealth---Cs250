package final_project;

import com.google.gson.*;
import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class JsonHandler {
    private static final String FILE_PATH = "data.json";
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create(); //Using external library for JSON

    private static JsonObject loadData() {
        try {
            if (!Files.exists(Paths.get(FILE_PATH))) {
                return createInitialJson();
            }
            String content = new String(Files.readAllBytes(Paths.get(FILE_PATH)));
            return gson.fromJson(content, JsonObject.class);
        } catch (IOException e) {
            return createInitialJson();
        }
    }

    private static void saveData(JsonObject data) {
        try {
            Files.write(Paths.get(FILE_PATH), gson.toJson(data).getBytes());
        } catch (IOException e) {}
    }

    private static JsonObject createInitialJson() {
        JsonObject root = new JsonObject();
        root.add("doctor", new JsonArray());
        root.add("patient", new JsonArray());
        root.add("messages", new JsonArray());
        JsonObject admin = new JsonObject();
        admin.addProperty("user", "admin");
        admin.addProperty("pass", "abc123");
        root.add("admin", admin);
        return root;
    }

    public static boolean checkLogin(String user, String pass, String type) {
        JsonObject data = loadData();
        
        if (type.equalsIgnoreCase("admin")) {
            JsonObject admin = data.getAsJsonObject("admin");
            return admin.get("user").getAsString().equals(user) && 
                   admin.get("pass").getAsString().equals(pass);
        }

        JsonArray users = data.getAsJsonArray(type);
        if (users == null) return false;

        for (JsonElement element : users) {
            JsonObject u = element.getAsJsonObject();
            if (u.get("user").getAsString().equals(user) && 
                u.get("password").getAsString().equals(pass)) {
                return true;
            }
        }
        return false;
    }

    public static void addUser(String type, String name, String user, String pass, String specialty) {
        JsonObject data = loadData();
        if (!data.has(type)) data.add(type, new JsonArray());

        JsonObject newUser = new JsonObject();
        newUser.addProperty("name", name);
        newUser.addProperty("user", user);
        newUser.addProperty("password", pass);
        newUser.addProperty("extra", specialty);
        newUser.add("appointment_history", new JsonArray());

        data.getAsJsonArray(type).add(newUser);
        saveData(data);
    }

    public static List<String> getMessages(String user) {
        List<String> list = new ArrayList<>();
        JsonObject data = loadData();
        if (!data.has("messages")) return list;

        for (JsonElement e : data.getAsJsonArray("messages")) {
            JsonObject m = e.getAsJsonObject();
            String sender = m.get("sender").getAsString();
            String receiver = m.get("receiver").getAsString();
            
            if (sender.equals(user) || receiver.equals(user)) {
                boolean deleted = false;
                JsonArray deletedBy = m.getAsJsonArray("deleted_by");
                for (JsonElement d : deletedBy) {
                    if (d.getAsString().equals(user)) deleted = true;
                }
                if (!deleted) {
                    list.add(sender + ": " + m.get("content").getAsString());
                }
            }
        }
        return list;
    }

    public static void sendMessage(String from, String to, String text) {
        JsonObject data = loadData();
        if (!data.has("messages")) data.add("messages", new JsonArray());

        JsonObject msg = new JsonObject();
        msg.addProperty("sender", from);
        msg.addProperty("receiver", to);
        msg.addProperty("content", text);
        msg.add("deleted_by", new JsonArray());

        data.getAsJsonArray("messages").add(msg);
        saveData(data);
    }

    public static void softDeleteMessage(String user, String msgContent) {
        JsonObject data = loadData();
        if (!data.has("messages")) return;

        String contentToFind = msgContent.contains(": ") ? msgContent.split(": ", 2)[1] : msgContent;

        for (JsonElement e : data.getAsJsonArray("messages")) {
            JsonObject m = e.getAsJsonObject();
            if (m.get("content").getAsString().equals(contentToFind)) {
                m.getAsJsonArray("deleted_by").add(user);
            }
        }
        saveData(data);
    }

    public static List<String> getPatientAppointments(String user) {
        List<String> list = new ArrayList<>();
        JsonObject data = loadData();
        JsonArray patients = data.getAsJsonArray("patient");

        for (JsonElement p : patients) {
            JsonObject patient = p.getAsJsonObject();
            if (patient.get("user").getAsString().equals(user)) {
                JsonArray appts = patient.getAsJsonArray("appointment_history");
                for (JsonElement a : appts) {
                    JsonObject appt = a.getAsJsonObject();
                    list.add(appt.get("date").getAsString() + " with " + appt.get("doctor").getAsString());
                }
            }
        }
        return list;
    }

    public static List<String> getDoctorAppointments(String doctorUser) {
        List<String> list = new ArrayList<>();
        JsonObject data = loadData();
        JsonArray patients = data.getAsJsonArray("patient");

        for (JsonElement p : patients) {
            JsonObject patient = p.getAsJsonObject();
            JsonArray appts = patient.getAsJsonArray("appointment_history");
            for (JsonElement a : appts) {
                JsonObject appt = a.getAsJsonObject();
                if (appt.get("doctor").getAsString().equalsIgnoreCase(doctorUser)) {
                    list.add("Appt with " + patient.get("name").getAsString() + " on " + appt.get("date").getAsString());
                }
            }
        }
        return list;
    }

    public static void addAppointment(String patientUser, String doctorName, String date, String reason) {
        JsonObject data = loadData();
        JsonArray patients = data.getAsJsonArray("patient");

        for (JsonElement p : patients) {
            JsonObject patient = p.getAsJsonObject();
            if (patient.get("user").getAsString().equals(patientUser)) {
                JsonObject appt = new JsonObject();
                appt.addProperty("doctor", doctorName);
                appt.addProperty("date", date);
                appt.addProperty("reason", reason);
                patient.getAsJsonArray("appointment_history").add(appt);
                break;
            }
        }
        saveData(data);
    }

    public static List<String> getAllNames(String type) {
        List<String> names = new ArrayList<>();
        JsonObject data = loadData();
        if (data.has(type)) {
            for (JsonElement e : data.getAsJsonArray(type)) {
                names.add(e.getAsJsonObject().get("name").getAsString());
            }
        }
        return names;
    }
}