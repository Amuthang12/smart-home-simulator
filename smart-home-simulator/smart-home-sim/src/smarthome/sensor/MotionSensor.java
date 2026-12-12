package smarthome.sensor;

import smarthome.exception.InvalidSettingException;

/** Value is 1 when motion is detected, 0 otherwise. */
public class MotionSensor extends AbstractSensor {
    public MotionSensor(String id, String name) { super(id, name); }

    @Override protected void validate(double v) {
        if (v != 0 && v != 1) throw new InvalidSettingException("Motion value must be 0 or 1");
    }
    @Override public String getType() { return "motion"; }
    @Override public String getUnit() { return ""; }
}
