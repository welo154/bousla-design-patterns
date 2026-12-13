package bousla.model.state;

import bousla.model.Event;
import bousla.model.Participant;

/** STATE pattern - Concrete State: the admin closed registration. */
public class ClosedState implements EventState {

    @Override
    public void register(Event event, Participant p) {
        throw new IllegalStateException("Registration for " + event.getTitle() + " is closed");
    }

    @Override
    public void cancel(Event event, Participant p) {
        // seat is released, but nobody can take it until registration re-opens
        event.removeAttendee(p);
        event.publish("CANCELLED", p);
    }

    @Override
    public void close(Event event) {
        throw new IllegalStateException("Registration for " + event.getTitle() + " is already closed");
    }

    @Override
    public void open(Event event) {
        // seats freed while closed go to the waiting list first
        while (event.getAvailableSeats() > 0 && event.hasWaitingList()) {
            event.promoteFromWaitingList();
        }
        if (event.getAvailableSeats() > 0) {
            event.setState(new OpenState());           // transition CLOSED -> OPEN
        } else {
            event.setState(new FullState());           // transition CLOSED -> FULL
        }
        event.publish("REGISTRATION_OPENED", null);
    }

    @Override
    public String getName() {
        return "CLOSED";
    }
}
