package bousla.model.observer;

import bousla.model.Event;
import bousla.model.Participant;

/** OBSERVER pattern - Observer interface. */
public interface EventObserver {

    /**
     * @param event       the event that changed
     * @param action      what happened, e.g. "REGISTERED", "WAITLISTED", "CANCELLED"
     * @param participant who it happened to (null for event-wide changes)
     */
    void update(Event event, String action, Participant participant);
}
