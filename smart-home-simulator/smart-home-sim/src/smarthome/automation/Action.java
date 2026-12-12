package smarthome.automation;

import smarthome.model.Controllable;

public enum Action {
    ON, OFF;

    /** Applies the action only if it changes something (avoids log spam). */
    public void applyTo(Controllable c) {
        if (this == ON && !c.isOn()) c.turnOn();
        else if (this == OFF && c.isOn()) c.turnOff();
    }
}
