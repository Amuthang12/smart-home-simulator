package smarthome.sensor;

public interface Sensor {
    String getId();
    String getName();
    String getType();
    String getUnit();
    double getValue();
    /** Feed a new reading (from real hardware, or typed in for the simulation). */
    void update(double value);
    void addListener(SensorListener listener);
}
