package smarthome.model;

import smarthome.exception.InvalidSettingException;

public class Light extends Device implements Adjustable {
    private int brightness = 100;

    public Light(String id, String name) { super(id, name); }

    @Override public String getType() { return "light"; }
    @Override public double getPowerWatts() { return isOn() ? 12.0 * brightness / 100 : 0; }

    @Override public String levelName() { return "brightness (%)"; }
    @Override public int getLevel() { return brightness; }
    @Override public int minLevel() { return 1; }
    @Override public int maxLevel() { return 100; }

    @Override
    public void setLevel(int level) {
        if (level < minLevel() || level > maxLevel())
            throw new InvalidSettingException("Brightness must be " + minLevel() + "-" + maxLevel());
        brightness = level;
    }

    @Override protected String extraInfo() { return "brightness " + brightness + "%"; }
    @Override protected String saveExtra() { return String.valueOf(brightness); }
    @Override protected void loadExtra(String d) { if (!d.isEmpty()) brightness = Integer.parseInt(d); }
}
