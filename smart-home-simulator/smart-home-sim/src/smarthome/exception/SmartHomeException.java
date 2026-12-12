package smarthome.exception;

/** Base class for all application-specific errors. */
public class SmartHomeException extends RuntimeException {
    public SmartHomeException(String message) { super(message); }
}
