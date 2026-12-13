package bousla.model.state;

import bousla.model.Event;
import bousla.model.Participant;

/** STATE pattern - Concrete State: seats are available. */
public class OpenState implements EventState {

    @Override
    public void register(Event event, Participant p) {
        event.addAttendee(p);
        event.publish("REGISTERED", p);
        if (event.getAvailableSeats() == 0) {
            event.setState(new FullState());           // transition OPEN -> FULL
            event.publish("EVENT_FULL", null);
        }
    }

    @Override
    public void cancel(Event event, Participant p) {
        event.removeAttendee(p);
        event.publish("CANCELLED", p);
    }

    @Override
    public void close(Event event) {
        event.setState(new ClosedState());             // transition OPEN -> CLOSED
        event.publish("REGISTRATION_CLOSED", null);
    }

    @Override
    public void open(Event event) {
        throw new IllegalStateException("Registration for " + event.getTitle() + " is already open");
    }

    @Override
    public String getName() {
        return "OPEN";
    }
}
