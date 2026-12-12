package smarthome.automation;

/** IF sensor <op> threshold THEN device <action>. */
public class Rule {
    private final String sensorId;
    private final Operator operator;
    private final double threshold;
    private final String deviceId;
    private final Action action;

    public Rule(String sensorId, Operator operator, double threshold, String deviceId, Action action) {
        this.sensorId = sensorId.toLowerCase();
        this.operator = operator;
        this.threshold = threshold;
        this.deviceId = deviceId.toLowerCase();
        this.action = action;
    }

    public boolean matches(double reading) { return operator.test(reading, threshold); }

    public String getSensorId() { return sensorId; }
    public Operator getOperator() { return operator; }
    public double getThreshold() { return threshold; }
    public String getDeviceId() { return deviceId; }
    public Action getAction() { return action; }

    @Override
    public String toString() {
        return "IF " + sensorId + " " + operator.symbol() + " " + threshold + " THEN " + deviceId + " " + action;
    }
}
