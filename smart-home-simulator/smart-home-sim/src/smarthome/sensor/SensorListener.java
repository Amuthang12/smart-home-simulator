package smarthome.sensor;

/** Observer interface: notified whenever a sensor gets a new reading. */
public interface SensorListener {
    void onReading(Sensor sensor, double value);
}
