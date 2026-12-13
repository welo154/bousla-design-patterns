package bousla.service;

import bousla.model.Event;
import bousla.model.Participant;
import bousla.model.policy.RegistrationPolicy;
import java.util.List;

/**
 * PROXY pattern - Protection Proxy.
 * Stands in front of the TicketingFacade and checks the role of the
 * signed-in user before letting a request through - like Bousla's
 * /admin pages (admin only) and /staff/scan (staff or admin).
 */
public class AccessControlProxy implements EventService {

    private EventService realService;   // the TicketingFacade
    private String currentRole = "STUDENT";

    public AccessControlProxy(EventService realService) {
        this.realService = realService;
    }

    public void setCurrentRole(String role) {
        this.currentRole = role;
    }

    public String getCurrentRole() {
        return currentRole;
    }

    // ---- permission checks ----

    private void requireAdmin(String action) {
        if (!currentRole.equals("ADMIN")) {
            throw new SecurityException("Access denied: only ADMIN can " + action
                    + " (you are " + currentRole + ")");
        }
    }

    private void requireStaff(String action) {
        if (!currentRole.equals("STAFF") && !currentRole.equals("ADMIN")) {
            throw new SecurityException("Access denied: only STAFF or ADMIN can " + action
                    + " (you are " + currentRole + ")");
        }
    }

    // ---- open to everyone: forwarded as they are ----

    @Override
    public void addParticipant(Participant p) { realService.addParticipant(p); }

    @Override
    public void register(String participantId, String eventId) { realService.register(participantId, eventId); }

    @Override
    public void cancel(String participantId, String eventId) { realService.cancel(participantId, eventId); }

    @Override
    public List<Event> getEvents() { return realService.getEvents(); }

    @Override
    public Event getEvent(String eventId) { return realService.getEvent(eventId); }

    // ---- staff ----

    @Override
    public void checkIn(String participantId, String eventId) {
        requireStaff("approve entry");
        realService.checkIn(participantId, eventId);
    }

    // ---- admin ----

    @Override
    public void addEvent(Event event) {
        requireAdmin("create events");
        realService.addEvent(event);
    }

    @Override
    public void closeRegistration(String eventId) {
        requireAdmin("close registration");
        realService.closeRegistration(eventId);
    }

    @Override
    public void openRegistration(String eventId) {
        requireAdmin("open registration");
        realService.openRegistration(eventId);
    }

    @Override
    public void changePolicy(String eventId, RegistrationPolicy policy) {
        requireAdmin("change the registration policy");
        realService.changePolicy(eventId, policy);
    }

    @Override
    public List<String> getAuditLog() {
        requireAdmin("read the audit log");
        return realService.getAuditLog();
    }
}
