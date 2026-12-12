package smarthome.sensor;

import smarthome.exception.InvalidSettingException;

public class TemperatureSensor extends AbstractSensor {
    public TemperatureSensor(String id, String name) { super(id, name); }

    @Override protected void validate(double v) {
        if (v < -50 || v > 80) throw new InvalidSettingException("Temperature out of range (-50 to 80 C)");
    }
    @Override public String getType() { return "temperature"; }
    @Override public String getUnit() { return "C"; }
}
