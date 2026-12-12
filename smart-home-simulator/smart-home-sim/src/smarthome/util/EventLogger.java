package smarthome.util;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Singleton activity log shared by the whole application. */
public final class EventLogger {
    private static final EventLogger INSTANCE = new EventLogger();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private final List<String> entries = new ArrayList<>();

    private EventLogger() { }

    public static EventLogger getInstance() { return INSTANCE; }

    public synchronized void log(String message) {
        String entry = LocalTime.now().format(FMT) + "  " + message;
        entries.add(entry);
        System.out.println("  [log] " + entry);
    }

    public synchronized List<String> recent(int n) {
        return new ArrayList<>(entries.subList(Math.max(0, entries.size() - n), entries.size()));
    }
}
