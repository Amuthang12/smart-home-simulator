package smarthome.automation;

import smarthome.exception.SmartHomeException;
import smarthome.model.Home;
import smarthome.sensor.Sensor;
import smarthome.sensor.SensorListener;
import smarthome.util.EventLogger;

/** Observer: listens to every sensor in the home and fires matching rules. */
public class RuleEngine implements SensorListener {
    private final Home home;

    public RuleEngine(Home home) {
        this.home = home;
        for (Sensor s : home.getSensors()) s.addListener(this);
    }

    /** Call when a sensor is added after the engine was created. */
    public void attach(Sensor s) { s.addListener(this); }

    @Override
    public void onReading(Sensor sensor, double value) {
        EventLogger.getInstance().log("Sensor " + sensor.getName() + " reads " + value + sensor.getUnit());
        for (Rule rule : home.getRules()) {
            if (!rule.getSensorId().equalsIgnoreCase(sensor.getId()) || !rule.matches(value)) continue;
            try {
                rule.getAction().applyTo(home.requireDevice(rule.getDeviceId()));
            } catch (SmartHomeException e) {
                EventLogger.getInstance().log("Rule failed (" + rule + "): " + e.getMessage());
            }
        }
    }
}
