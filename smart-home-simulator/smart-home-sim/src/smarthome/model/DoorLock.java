package smarthome.model;

/** For a lock, "on" means locked. Overrides getStatus to show that. */
public class DoorLock extends Device {
    public DoorLock(String id, String name) { super(id, name); }

    @Override public String getType() { return "lock"; }
    @Override public double getPowerWatts() { return 1; }

    @Override
    public String getStatus() {
        return String.format("%-12s %-22s %-8s%s", getId(), getName(), isOn() ? "LOCKED" : "UNLOCKED",
                isOnline() ? "" : "  (OFFLINE)");
    }

    @Override protected String saveExtra() { return ""; }
    @Override protected void loadExtra(String d) { }
}
