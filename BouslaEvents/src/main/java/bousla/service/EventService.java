package bousla.service;

import bousla.model.Event;
import bousla.model.Participant;
import bousla.model.policy.RegistrationPolicy;
import java.util.List;

/**
 * The one interface the Controller talks to.
 * PROXY pattern - Subject interface (implemented by the real TicketingFacade
 * and by AccessControlProxy, so the Controller cannot tell them apart).
 */
public interface EventService {

    // anyone
    void addParticipant(Participant p);
    void register(String participantId, String eventId);
    void cancel(String participantId, String eventId);
    List<Event> getEvents();
    Event getEvent(String eventId);

    // staff or admin
    void checkIn(String participantId, String eventId);

    // admin only
    void addEvent(Event event);
    void closeRegistration(String eventId);
    void openRegistration(String eventId);
    void changePolicy(String eventId, RegistrationPolicy policy);
    List<String> getAuditLog();
}
