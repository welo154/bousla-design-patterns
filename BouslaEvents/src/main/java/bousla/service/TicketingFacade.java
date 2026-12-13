package bousla.service;

import bousla.model.Event;
import bousla.model.Participant;
import bousla.model.observer.AuditLog;
import bousla.model.observer.CapacityMonitor;
import bousla.model.observer.EmailNotifier;
import bousla.model.policy.RegistrationPolicy;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * FACADE pattern - Facade.
 * One simple class in front of the ticketing subsystem: event and participant
 * look-ups, the Event state machine, the policies, and the observers.
 * The Controller calls register("P1", "E1") and never touches those parts.
 *
 * It is also the PROXY pattern's Real Subject (it does the real work,
 * without any permission checks).
 */
public class TicketingFacade implements EventService {

    private Map<String, Event> events = new LinkedHashMap<>();
    private Map<String, Participant> participants = new LinkedHashMap<>();

    // the observers every event gets
    private EmailNotifier emailNotifier = new EmailNotifier();
    private AuditLog auditLog = new AuditLog();
    private CapacityMonitor capacityMonitor = new CapacityMonitor();

    @Override
    public void addEvent(Event event) {
        if (events.containsKey(event.getId())) {
            throw new IllegalArgumentException("Event " + event.getId() + " already exists");
        }
        event.registerObserver(emailNotifier);
        event.registerObserver(auditLog);
        event.registerObserver(capacityMonitor);
        events.put(event.getId(), event);
    }

    @Override
    public void addParticipant(Participant p) {
        if (participants.containsKey(p.getId())) {
            throw new IllegalArgumentException("Participant " + p.getId() + " already exists");
        }
        participants.put(p.getId(), p);
    }

    @Override
    public void register(String participantId, String eventId) {
        findEvent(eventId).register(findParticipant(participantId));
    }

    @Override
    public void cancel(String participantId, String eventId) {
        findEvent(eventId).cancel(findParticipant(participantId));
    }

    @Override
    public void checkIn(String participantId, String eventId) {
        findEvent(eventId).checkIn(findParticipant(participantId));
    }

    @Override
    public void closeRegistration(String eventId) {
        findEvent(eventId).closeRegistration();
    }

    @Override
    public void openRegistration(String eventId) {
        findEvent(eventId).openRegistration();
    }

    @Override
    public void changePolicy(String eventId, RegistrationPolicy policy) {
        findEvent(eventId).setPolicy(policy);
    }

    @Override
    public List<Event> getEvents() {
        return new ArrayList<>(events.values());
    }

    @Override
    public Event getEvent(String eventId) {
        return findEvent(eventId);
    }

    @Override
    public List<String> getAuditLog() {
        return auditLog.getEntries();
    }

    // ---- private look-ups hidden from the Controller ----

    private Event findEvent(String id) {
        Event e = events.get(id);
        if (e == null) {
            throw new IllegalArgumentException("No event with ID " + id);
        }
        return e;
    }

    private Participant findParticipant(String id) {
        Participant p = participants.get(id);
        if (p == null) {
            throw new IllegalArgumentException("No participant with ID " + id);
        }
        return p;
    }
}
