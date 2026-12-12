package smarthome.model;

/** Anything that can be switched on and off. */
public interface Controllable {
    void turnOn();
    void turnOff();
    boolean isOn();
}
