package bousla.model.state;

import bousla.model.Event;
import bousla.model.Participant;

/** STATE pattern - Concrete State: no seats left. */
public class FullState implements EventState {

    @Override
    public void register(Event event, Participant p) {
        if (!event.isWaitingListAllowed()) {
            throw new IllegalStateException(event.getTitle() + " is full and has no waiting list");
        }
        event.addToWaitingList(p);
        event.publish("WAITLISTED", p);
    }

    @Override
    public void cancel(Event event, Participant p) {
        event.removeAttendee(p);
        event.publish("CANCELLED", p);
        if (event.hasWaitingList()) {
            event.promoteFromWaitingList();            // seat goes to the waiting list, stays FULL
        } else {
            event.setState(new OpenState());           // transition FULL -> OPEN
            event.publish("SEAT_AVAILABLE", null);
        }
    }

    @Override
    public void close(Event event) {
        event.setState(new ClosedState());             // transition FULL -> CLOSED
        event.publish("REGISTRATION_CLOSED", null);
    }

    @Override
    public void open(Event event) {
        throw new IllegalStateException("Registration for " + event.getTitle() + " is already open");
    }

    @Override
    public String getName() {
        return "FULL";
    }
}
