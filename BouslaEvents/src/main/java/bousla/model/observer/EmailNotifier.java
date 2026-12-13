package bousla.model.observer;

import bousla.model.Event;
import bousla.model.Participant;

/**
 * OBSERVER pattern - Concrete Observer.
 * Simulates Bousla's confirmation e-mails (the ticket e-mail with the QR code).
 * It only reacts to changes that concern one participant.
 */
public class EmailNotifier implements EventObserver {

    @Override
    public void update(Event event, String action, Participant p) {
        if (p == null) {
            return; // event-wide changes are not e-mailed
        }
        String to = "  [E-mail to " + p.getName() + "] ";
        switch (action) {
            case "REGISTERED":
            case "PROMOTED_FROM_WAITING_LIST":
                System.out.println(to + "You're in! Your ticket for " + event.getTitle()
                        + " is BSL-" + event.getId() + "-" + p.getId());
                break;
            case "WAITLISTED":
                System.out.println(to + event.getTitle() + " is full. You are #"
                        + event.getWaitingList().size() + " on the waiting list.");
                break;
            case "CANCELLED":
                System.out.println(to + "Your ticket for " + event.getTitle() + " was cancelled.");
                break;
            case "CHECKED_IN":
                System.out.println(to + "Welcome to " + event.getTitle() + "!");
                break;
            default:
                System.out.println(to + "Update about " + event.getTitle() + ": " + action);
        }
    }
}
