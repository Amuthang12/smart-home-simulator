package smarthome.model;

/** Devices with a numeric level (brightness, fan speed, temperature setpoint). */
public interface Adjustable {
    String levelName();
    int getLevel();
    void setLevel(int level);
    int minLevel();
    int maxLevel();
}
