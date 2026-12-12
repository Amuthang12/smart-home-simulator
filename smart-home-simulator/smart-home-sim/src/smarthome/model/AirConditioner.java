package smarthome.model;

import smarthome.exception.InvalidSettingException;

public class AirConditioner extends Device implements Adjustable {
    private int targetTemp = 24;

    public AirConditioner(String id, String name) { super(id, name); }

    @Override public String getType() { return "ac"; }
    @Override public double getPowerWatts() { return isOn() ? 1000 + (30 - targetTemp) * 40 : 0; }

    @Override public String levelName() { return "target temperature (C)"; }
    @Override public int getLevel() { return targetTemp; }
    @Override public int minLevel() { return 16; }
    @Override public int maxLevel() { return 30; }

    @Override
    public void setLevel(int level) {
        if (level < minLevel() || level > maxLevel())
            throw new InvalidSettingException("AC temperature must be " + minLevel() + "-" + maxLevel());
        targetTemp = level;
    }

    @Override protected String extraInfo() { return "target " + targetTemp + "C"; }
    @Override protected String saveExtra() { return String.valueOf(targetTemp); }
    @Override protected void loadExtra(String d) { if (!d.isEmpty()) targetTemp = Integer.parseInt(d); }
}
