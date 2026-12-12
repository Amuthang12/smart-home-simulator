package smarthome.sensor;

import java.util.ArrayList;
import java.util.List;

/** Subject in the Observer pattern: validates a reading, stores it, notifies listeners. */
public abstract class AbstractSensor implements Sensor {
    private final String id;
    private final String name;
    private double value;
    private final List<SensorListener> listeners = new ArrayList<>();

    protected AbstractSensor(String id, String name) { this.id = id; this.name = name; }

    protected abstract void validate(double value);

    @Override
    public void update(double newValue) {
        validate(newValue);
        this.value = newValue;
        for (SensorListener l : listeners) l.onReading(this, newValue);
    }

    @Override public void addListener(SensorListener l) { listeners.add(l); }
    @Override public String getId() { return id; }
    @Override public String getName() { return name; }
    @Override public double getValue() { return value; }
}
