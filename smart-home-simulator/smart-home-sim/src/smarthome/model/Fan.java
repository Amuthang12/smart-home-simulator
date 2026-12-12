package smarthome.model;

import smarthome.exception.InvalidSettingException;

public class Fan extends Device implements Adjustable {
    private int speed = 1;

    public Fan(String id, String name) { super(id, name); }

    @Override public String getType() { return "fan"; }
    @Override public double getPowerWatts() { return isOn() ? 20 + 10.0 * speed : 0; }

    @Override public String levelName() { return "speed"; }
    @Override public int getLevel() { return speed; }
    @Override public int minLevel() { return 1; }
    @Override public int maxLevel() { return 5; }

    @Override
    public void setLevel(int level) {
        if (level < minLevel() || level > maxLevel())
            throw new InvalidSettingException("Fan speed must be " + minLevel() + "-" + maxLevel());
        speed = level;
    }

    @Override protected String extraInfo() { return "speed " + speed; }
    @Override protected String saveExtra() { return String.valueOf(speed); }
    @Override protected void loadExtra(String d) { if (!d.isEmpty()) speed = Integer.parseInt(d); }
}
