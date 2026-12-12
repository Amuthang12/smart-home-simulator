package smarthome.automation;

public enum Operator {
    GREATER(">") { @Override public boolean test(double reading, double threshold) { return reading > threshold; } },
    LESS("<")    { @Override public boolean test(double reading, double threshold) { return reading < threshold; } };

    private final String symbol;
    Operator(String symbol) { this.symbol = symbol; }
    public String symbol() { return symbol; }
    public abstract boolean test(double reading, double threshold);

    public static Operator fromSymbol(String s) {
        for (Operator o : values()) if (o.symbol.equals(s)) return o;
        throw new smarthome.exception.InvalidSettingException("Operator must be > or <");
    }
}
