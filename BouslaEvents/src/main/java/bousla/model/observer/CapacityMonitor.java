package bousla.model.observer;

import bousla.model.Event;
import bousla.model.Participant;

/**
 * OBSERVER pattern - Concrete Observer.
 * Simulates the admin dashboard seat counter: it only speaks up
 * when capacity matters (event full, last seat, seat released).
 */
public class CapacityMonitor implements EventObserver {

    @Override
    public void update(Event event, String action, Participant p) {
        if (action.equals("EVENT_FULL")) {
            System.out.println("  [Dashboard] " + event.getTitle() + " is now FULL ("
                    + event.getCapacity() + "/" + event.getCapacity() + ")");
        } else if (action.equals("SEAT_AVAILABLE")) {
            System.out.println("  [Dashboard] A seat opened in " + event.getTitle());
        } else if (action.equals("REGISTERED") && event.getAvailableSeats() == 1) {
            System.out.println("  [Dashboard] Only 1 seat left in " + event.getTitle());
        }
    }
}
