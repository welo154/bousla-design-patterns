package bousla.model.state;

import bousla.model.Event;
import bousla.model.Participant;

/**
 * STATE pattern - State interface.
 * The same request (register, cancel, close, open) behaves differently
 * when the event is OPEN, FULL or CLOSED.
 */
public interface EventState {

    void register(Event event, Participant p);

    void cancel(Event event, Participant p);

    void close(Event event);

    void open(Event event);

    String getName();
}
