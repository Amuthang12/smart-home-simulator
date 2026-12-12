package smarthome.util;

import smarthome.exception.InvalidSettingException;
import smarthome.model.*;
import smarthome.sensor.*;

/** Factory pattern: callers ask for a type by name and get the right subclass. */
public final class DeviceFactory {
    private DeviceFactory() { }

    public static Device createDevice(String type, String id, String name) {
        return switch (type.toLowerCase()) {
            case "light" -> new Light(id, name);
            case "fan" -> new Fan(id, name);
            case "ac" -> new AirConditioner(id, name);
            case "lock" -> new DoorLock(id, name);
            default -> throw new InvalidSettingException("Unknown device type '" + type + "' (light, fan, ac, lock)");
        };
    }

    public static Sensor createSensor(String type, String id, String name) {
        return switch (type.toLowerCase()) {
            case "temperature" -> new TemperatureSensor(id, name);
            case "motion" -> new MotionSensor(id, name);
            default -> throw new InvalidSettingException("Unknown sensor type '" + type + "' (temperature, motion)");
        };
    }
}
