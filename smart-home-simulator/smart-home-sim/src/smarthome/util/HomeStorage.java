package smarthome.util;

import smarthome.automation.Action;
import smarthome.automation.Operator;
import smarthome.automation.Rule;
import smarthome.exception.SmartHomeException;
import smarthome.model.Device;
import smarthome.model.Home;
import smarthome.model.Room;
import smarthome.sensor.Sensor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Saves/loads a Home as a simple pipe-delimited text file. */
public final class HomeStorage {
    private HomeStorage() { }

    public static void save(Home home, Path file) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("HOME|" + home.getName());
        for (Room r : home.getRooms()) {
            lines.add("ROOM|" + r.getName());
            for (Device d : r.getDevices())
                lines.add("DEVICE|" + r.getName() + "|" + d.getType() + "|" + d.getId() + "|" + d.getName() + "|" + d.serialize());
        }
        for (Sensor s : home.getSensors())
            lines.add("SENSOR|" + s.getType() + "|" + s.getId() + "|" + s.getName());
        for (Rule r : home.getRules())
            lines.add("RULE|" + r.getSensorId() + "|" + r.getOperator().symbol() + "|" + r.getThreshold()
                    + "|" + r.getDeviceId() + "|" + r.getAction());
        Files.write(file, lines);
    }

    public static Home load(Path file) throws IOException {
        Home home = null;
        for (String line : Files.readAllLines(file)) {
            String[] p = line.split("\\|", -1);
            switch (p[0]) {
                case "HOME" -> home = new Home(p[1]);
                case "ROOM" -> home.getOrCreateRoom(p[1]);
                case "DEVICE" -> {
                    Device d = DeviceFactory.createDevice(p[2], p[3], p[4]);
                    d.restore(p[5]);
                    home.addDevice(p[1], d);
                }
                case "SENSOR" -> home.addSensor(DeviceFactory.createSensor(p[1], p[2], p[3]));
                case "RULE" -> home.addRule(new Rule(p[1], Operator.fromSymbol(p[2]),
                        Double.parseDouble(p[3]), p[4], Action.valueOf(p[5])));
                default -> throw new SmartHomeException("Corrupt save file line: " + line);
            }
        }
        if (home == null) throw new SmartHomeException("Save file is empty");
        return home;
    }
}
