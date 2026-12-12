package smarthome.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Composition: a Room owns its Devices. */
public class Room {
    private final String name;
    private final List<Device> devices = new ArrayList<>();

    public Room(String name) { this.name = name; }

    void addDevice(Device d) { devices.add(d); }

    public double totalPowerWatts() {
        return devices.stream().mapToDouble(Device::getPowerWatts).sum();
    }

    public String getName() { return name; }
    public List<Device> getDevices() { return Collections.unmodifiableList(devices); }
}
