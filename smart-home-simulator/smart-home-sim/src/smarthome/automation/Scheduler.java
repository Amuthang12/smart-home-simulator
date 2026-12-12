package smarthome.automation;

import smarthome.exception.SmartHomeException;
import smarthome.model.Device;
import smarthome.util.EventLogger;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/** Runs a device action after a delay on a background thread. */
public class Scheduler {
    private final ScheduledExecutorService pool = Executors.newScheduledThreadPool(1, r -> {
        Thread t = new Thread(r, "scheduler");
        t.setDaemon(true);
        return t;
    });

    public void schedule(Device device, Action action, long delaySeconds) {
        pool.schedule(() -> {
            try {
                action.applyTo(device);
            } catch (SmartHomeException e) {
                EventLogger.getInstance().log("Scheduled task failed: " + e.getMessage());
            }
        }, delaySeconds, TimeUnit.SECONDS);
        EventLogger.getInstance().log("Scheduled: " + device.getName() + " " + action + " in " + delaySeconds + "s");
    }

    public void shutdown() { pool.shutdownNow(); }
}
