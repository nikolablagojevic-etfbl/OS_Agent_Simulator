package src.logger;

import java.util.ArrayList;
import java.util.List;

public class EventLogger {
    private final List<String> eventLogs = new ArrayList<>();
    private final List<String> rejectedLocks = new ArrayList<>();

    public void log(int time, String message) {
        String entry = String.format("[%d] %s", time, message);
        eventLogs.add(entry);
    }

    public void logRejectedLock(int time, String message) {
        String entry = String.format("[%d] %s", time, message);
        rejectedLocks.add(entry);
    }

    public void printLogs() {
        System.out.println("=== Dnevnik događaja ===");
        for (String log : eventLogs) {
            System.out.println(log);
        }
    }

    public void printRejectedLocks() {
        System.out.println("=== Odbijena zaključavanja ===");
        if (rejectedLocks.isEmpty()) {
            System.out.println("Nema odbijenih zaključavanja.");
        } else {
            for (String rejected : rejectedLocks) {
                System.out.println(rejected);
            }
        }
    }

    public List<String> getEventLogs() {
        return eventLogs;
    }

    public List<String> getRejectedLocks() {
        return rejectedLocks;
    }
}