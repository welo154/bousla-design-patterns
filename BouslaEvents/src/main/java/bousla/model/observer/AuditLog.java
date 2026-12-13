package bousla.model.observer;

import bousla.model.Event;
import bousla.model.Participant;
import java.util.ArrayList;
import java.util.List;

/**
 * OBSERVER pattern - Concrete Observer.
 * Simulates the admin "Audit log" page of Bousla: it records every change.
 */
public class AuditLog implements EventObserver {

    private List<String> entries = new ArrayList<>();

    @Override
    public void update(Event event, String action, Participant p) {
        String who = (p == null) ? "-" : p.getId();
        String line = "#" + (entries.size() + 1) + " " + event.getId() + " " + action
                + " " + who + " | seats left: " + event.getAvailableSeats()
                + " | status: " + event.getStatus();
        entries.add(line);
        System.out.println("  [Audit log] " + line);
    }

    public List<String> getEntries() {
        return entries;
    }
}
