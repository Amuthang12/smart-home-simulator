package smarthome.exception;

public class DeviceNotFoundException extends SmartHomeException {
    public DeviceNotFoundException(String id) { super("No device or sensor with id '" + id + "'"); }
}
