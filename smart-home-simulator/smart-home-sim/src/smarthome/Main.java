package smarthome;

import smarthome.automation.*;
import smarthome.exception.InvalidSettingException;
import smarthome.exception.SmartHomeException;
import smarthome.model.*;
import smarthome.sensor.Sensor;
import smarthome.util.*;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;

public class Main {
    private static final Scanner IN = new Scanner(System.in);
    private static final Path SAVE_FILE = Path.of("smarthome.dat");
    private static final Scheduler SCHEDULER = new Scheduler();
    private static Home home;
    private static RuleEngine engine;

    public static void main(String[] args) {
        useHome(sampleHome());
        System.out.println("Welcome to " + home.getName() + " (Smart Home Simulator)");
        boolean running = true;
        while (running) {
            printMenu();
            String choice = prompt("Choose");
            try {
                switch (choice) {
                    case "1" -> listDevices();
                    case "2" -> toggleDevice();
                    case "3" -> adjustDevice();
                    case "4" -> addDevice();
                    case "5" -> simulateSensor();
                    case "6" -> addRule();
                    case "7" -> listRules();
                    case "8" -> scheduleAction();
                    case "9" -> toggleOnline();
                    case "10" -> showEnergy();
                    case "11" -> EventLogger.getInstance().recent(15).forEach(e -> System.out.println("  " + e));
                    case "12" -> { HomeStorage.save(home, SAVE_FILE); System.out.println("  Saved to " + SAVE_FILE); }
                    case "13" -> { useHome(HomeStorage.load(SAVE_FILE)); System.out.println("  Loaded " + home.getName()); }
                    case "0" -> running = false;
                    default -> System.out.println("  Invalid choice");
                }
            } catch (SmartHomeException e) {
                System.out.println("  ! " + e.getMessage());
            } catch (IOException e) {
                System.out.println("  ! File error: " + e.getMessage());
            } catch (RuntimeException e) {
                System.out.println("  ! Unexpected problem: " + e);
            }
        }
        SCHEDULER.shutdown();
        System.out.println("Goodbye!");
    }

    // ---------------------------------------------------------------- setup
    private static void useHome(Home h) {
        home = h;
        engine = new RuleEngine(home);
    }

    private static Home sampleHome() {
        Home h = new Home("My Smart Home");
        h.addDevice("Living Room", DeviceFactory.createDevice("light", "light1", "Living Room Light"));
        h.addDevice("Living Room", DeviceFactory.createDevice("fan", "fan1", "Ceiling Fan"));
        h.addDevice("Living Room", DeviceFactory.createDevice("ac", "ac1", "Living Room AC"));
        h.addDevice("Bedroom", DeviceFactory.createDevice("light", "light2", "Bedside Light"));
        h.addDevice("Entrance", DeviceFactory.createDevice("lock", "lock1", "Front Door"));
        h.addSensor(DeviceFactory.createSensor("temperature", "temp1", "Living Room Thermometer"));
        h.addSensor(DeviceFactory.createSensor("motion", "motion1", "Entrance Motion Sensor"));
        h.addRule(new Rule("temp1", Operator.GREATER, 30, "fan1", Action.ON));
        h.addRule(new Rule("temp1", Operator.GREATER, 34, "ac1", Action.ON));
        h.addRule(new Rule("temp1", Operator.LESS, 26, "ac1", Action.OFF));
        h.addRule(new Rule("motion1", Operator.GREATER, 0, "light1", Action.ON));
        return h;
    }

    // ------------------------------------------------------------- commands
    private static void printMenu() {
        System.out.println("""

                ===== MENU =====
                 1 List devices & sensors     8 Schedule an action
                 2 Toggle a device            9 Take device offline / online
                 3 Adjust level               10 Energy usage
                 4 Add device or sensor       11 Activity log
                 5 Simulate sensor reading    12 Save home
                 6 Add automation rule        13 Load home
                 7 List rules                 0 Exit""");
    }

    private static void listDevices() {
        for (Room r : home.getRooms()) {
            System.out.println("  [" + r.getName() + "]");
            for (Device d : r.getDevices()) System.out.println("    " + d.getStatus());
        }
        System.out.println("  [Sensors]");
        for (Sensor s : home.getSensors())
            System.out.printf("    %-12s %-26s %s%s%n", s.getId(), s.getName(), s.getValue(), s.getUnit());
    }

    private static void toggleDevice() {
        Device d = home.requireDevice(prompt("Device id"));
        if (d.isOn()) d.turnOff(); else d.turnOn();
    }

    private static void adjustDevice() {
        Device d = home.requireDevice(prompt("Device id"));
        if (!(d instanceof Adjustable a)) throw new InvalidSettingException(d.getName() + " has no adjustable level");
        int level = readInt("New " + a.levelName() + " (" + a.minLevel() + "-" + a.maxLevel() + ")");
        a.setLevel(level);
        EventLogger.getInstance().log(d.getName() + " " + a.levelName() + " set to " + level);
    }

    private static void addDevice() {
        String kind = prompt("Add (d)evice or (s)ensor").toLowerCase();
        if (kind.startsWith("s")) {
            Sensor s = DeviceFactory.createSensor(prompt("Type (temperature/motion)"),
                    prompt("Id").toLowerCase(), prompt("Name"));
            home.addSensor(s);
            engine.attach(s);
        } else {
            String type = prompt("Type (light/fan/ac/lock)");
            String id = prompt("Id").toLowerCase();
            String name = prompt("Name");
            home.addDevice(prompt("Room"), DeviceFactory.createDevice(type, id, name));
        }
        System.out.println("  Added.");
    }

    private static void simulateSensor() {
        Sensor s = home.requireSensor(prompt("Sensor id"));
        s.update(readDouble("Reading (" + s.getType() + ")"));
    }

    private static void addRule() {
        String sensor = prompt("Sensor id");
        Operator op = Operator.fromSymbol(prompt("Operator (> or <)"));
        double threshold = readDouble("Threshold");
        String device = prompt("Device id");
        Action action = parseAction(prompt("Action (on/off)"));
        home.addRule(new Rule(sensor, op, threshold, device, action));
        System.out.println("  Rule added.");
    }

    private static void listRules() {
        if (home.getRules().isEmpty()) System.out.println("  (no rules)");
        int i = 1;
        for (Rule r : home.getRules()) System.out.println("  " + i++ + ". " + r);
    }

    private static void scheduleAction() {
        Device d = home.requireDevice(prompt("Device id"));
        Action action = parseAction(prompt("Action (on/off)"));
        SCHEDULER.schedule(d, action, readInt("Delay in seconds"));
    }

    private static void toggleOnline() {
        Device d = home.requireDevice(prompt("Device id"));
        d.setOnline(!d.isOnline());
        EventLogger.getInstance().log(d.getName() + " is now " + (d.isOnline() ? "online" : "OFFLINE"));
    }

    private static void showEnergy() {
        for (Room r : home.getRooms())
            System.out.printf("  %-14s %8.1f W%n", r.getName(), r.totalPowerWatts());
        System.out.printf("  %-14s %8.1f W%n", "TOTAL", home.totalPowerWatts());
    }

    // -------------------------------------------------------------- helpers
    private static Action parseAction(String s) {
        try { return Action.valueOf(s.trim().toUpperCase()); }
        catch (IllegalArgumentException e) { throw new InvalidSettingException("Action must be on or off"); }
    }

    private static String prompt(String label) {
        System.out.print(label + "> ");
        return IN.hasNextLine() ? IN.nextLine().trim() : "0";
    }

    private static int readInt(String label) {
        try { return Integer.parseInt(prompt(label)); }
        catch (NumberFormatException e) { throw new InvalidSettingException("Please enter a whole number"); }
    }

    private static double readDouble(String label) {
        try { return Double.parseDouble(prompt(label)); }
        catch (NumberFormatException e) { throw new InvalidSettingException("Please enter a number"); }
    }
}
