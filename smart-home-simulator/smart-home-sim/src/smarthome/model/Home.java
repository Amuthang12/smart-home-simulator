package smarthome.model;

import smarthome.automation.Rule;
import smarthome.exception.DeviceNotFoundException;
import smarthome.exception.InvalidSettingException;
import smarthome.sensor.Sensor;

import java.util.*;

/** Aggregate root: a Home has Rooms (with Devices), Sensors and automation Rules. */
public class Home {
    private final String name;
    private final Map<String, Room> rooms = new LinkedHashMap<>();
    private final Map<String, Sensor> sensors = new LinkedHashMap<>();
    private final List<Rule> rules = new ArrayList<>();

    public Home(String name) { this.name = name; }

    public Room getOrCreateRoom(String roomName) {
        return rooms.computeIfAbsent(roomName, Room::new);
    }

    public void addDevice(String roomName, Device device) {
        if (findDevice(device.getId()).isPresent() || sensors.containsKey(device.getId()))
            throw new InvalidSettingException("Id '" + device.getId() + "' is already in use");
        getOrCreateRoom(roomName).addDevice(device);
    }

    public void addSensor(Sensor s) {
        if (findDevice(s.getId()).isPresent() || sensors.containsKey(s.getId()))
            throw new InvalidSettingException("Id '" + s.getId() + "' is already in use");
        sensors.put(s.getId(), s);
    }

    public void addRule(Rule r) {
        requireSensor(r.getSensorId());
        requireDevice(r.getDeviceId());
        rules.add(r);
    }

    public Optional<Device> findDevice(String id) {
        return rooms.values().stream().flatMap(r -> r.getDevices().stream())
                .filter(d -> d.getId().equalsIgnoreCase(id)).findFirst();
    }

    public Device requireDevice(String id) {
        return findDevice(id).orElseThrow(() -> new DeviceNotFoundException(id));
    }

    public Sensor requireSensor(String id) {
        Sensor s = sensors.get(id.toLowerCase());
        if (s == null) throw new DeviceNotFoundException(id);
        return s;
    }

    public double totalPowerWatts() { return rooms.values().stream().mapToDouble(Room::totalPowerWatts).sum(); }

    public String getName() { return name; }
    public Collection<Room> getRooms() { return Collections.unmodifiableCollection(rooms.values()); }
    public Collection<Sensor> getSensors() { return Collections.unmodifiableCollection(sensors.values()); }
    public List<Rule> getRules() { return Collections.unmodifiableList(rules); }
}
