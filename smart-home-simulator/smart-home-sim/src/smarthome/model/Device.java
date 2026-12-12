package smarthome.model;

import smarthome.exception.DeviceOfflineException;
import smarthome.util.EventLogger;

/**
 * Abstraction + encapsulation: common state and behaviour of every device.
 * turnOn/turnOff are template methods; subclasses supply the specifics.
 */
public abstract class Device implements Controllable {
    private final String id;
    private final String name;
    private boolean on;
    private boolean online = true;

    protected Device(String id, String name) {
        this.id = id;
        this.name = name;
    }

    // ---- template methods -------------------------------------------------
    @Override
    public void turnOn() {
        ensureOnline();
        on = true;
        EventLogger.getInstance().log(name + " turned ON");
    }

    @Override
    public void turnOff() {
        ensureOnline();
        on = false;
        EventLogger.getInstance().log(name + " turned OFF");
    }

    private void ensureOnline() {
        if (!online) throw new DeviceOfflineException(name + " is offline");
    }

    // ---- to be implemented by subclasses ---------------------------------
    public abstract String getType();
    /** Current power draw in watts (0 when off). */
    public abstract double getPowerWatts();
    protected abstract String saveExtra();
    protected abstract void loadExtra(String data);

    // ---- shared behaviour -------------------------------------------------
    public String getStatus() {
        return String.format("%-12s %-22s %-4s %s%s", id, name, on ? "ON" : "OFF", extraInfo(),
                online ? "" : "  (OFFLINE)");
    }

    protected String extraInfo() { return ""; }

    public String serialize() { return on + "," + online + "," + saveExtra(); }

    public void restore(String data) {
        String[] p = data.split(",", 3);
        on = Boolean.parseBoolean(p[0]);
        online = Boolean.parseBoolean(p[1]);
        loadExtra(p.length > 2 ? p[2] : "");
    }

    public String getId() { return id; }
    public String getName() { return name; }
    @Override public boolean isOn() { return on; }
    public boolean isOnline() { return online; }
    public void setOnline(boolean online) { this.online = online; }
}
