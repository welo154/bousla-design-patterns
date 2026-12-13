package bousla.model;

import bousla.model.observer.EventObserver;
import bousla.model.observer.EventSubject;
import bousla.model.policy.RegistrationPolicy;
import bousla.model.state.EventState;
import bousla.model.state.OpenState;
import java.util.ArrayList;
import java.util.List;

/**
 * A campus event, e.g. "Bousla Summit 2027".
 *
 * Patterns used here:
 *  - State    : Event is the CONTEXT; it delegates register/cancel to its current EventState.
 *  - Strategy : Event is the CONTEXT; it asks its RegistrationPolicy who is eligible.
 *  - Observer : Event is the CONCRETE SUBJECT; it notifies observers when seats/registrations change.
 */
public class Event implements EventSubject {

    private String id;
    private String title;
    private String date;
    private int capacity;
    private boolean waitingListAllowed;

    private List<Participant> attendees = new ArrayList<>();
    private List<Participant> waitingList = new ArrayList<>();
    private List<Participant> checkedIn = new ArrayList<>();

    private EventState state = new OpenState();          // State
    private RegistrationPolicy policy;                    // Strategy
    private List<EventObserver> observers = new ArrayList<>(); // Observer

    // latest change, pushed to observers
    private String lastAction;
    private Participant lastParticipant;

    public Event(String id, String title, String date, int capacity,
                 boolean waitingListAllowed, RegistrationPolicy policy) {
        this.id = id;
        this.title = title;
        this.date = date;
        this.capacity = capacity;
        this.waitingListAllowed = waitingListAllowed;
        this.policy = policy;
    }

    // ------------------------------------------------------------------
    // Operations (called by the facade)
    // ------------------------------------------------------------------

    public void register(Participant p) {
        if (attendees.contains(p) || waitingList.contains(p)) {
            throw new IllegalStateException("Duplicate registration: " + p.getName()
                    + " is already registered or waiting for " + title);
        }
        String reason = policy.checkEligibility(p);   // Strategy decides
        if (reason != null) {
            throw new IllegalArgumentException("Not eligible under '" + policy.getName() + "': " + reason);
        }
        state.register(this, p);                       // State decides
    }

    public void cancel(Participant p) {
        if (waitingList.contains(p)) {
            waitingList.remove(p);
            publish("LEFT_WAITING_LIST", p);
        } else if (attendees.contains(p)) {
            state.cancel(this, p);                     // State decides
        } else {
            throw new IllegalStateException("Invalid cancellation: " + p.getName()
                    + " has no registration for " + title);
        }
    }

    public void checkIn(Participant p) {
        if (!attendees.contains(p)) {
            throw new IllegalStateException("Check-in refused: " + p.getName() + " has no ticket for " + title);
        }
        if (checkedIn.contains(p)) {
            throw new IllegalStateException("Check-in refused: " + p.getName() + " is already inside");
        }
        checkedIn.add(p);
        publish("CHECKED_IN", p);
    }

    public void closeRegistration() {
        state.close(this);                             // State decides
    }

    public void openRegistration() {
        state.open(this);                              // State decides
    }

    // ------------------------------------------------------------------
    // Helpers used by the State classes
    // ------------------------------------------------------------------

    public void addAttendee(Participant p) { attendees.add(p); }
    public void removeAttendee(Participant p) { attendees.remove(p); checkedIn.remove(p); }
    public void addToWaitingList(Participant p) { waitingList.add(p); }
    public boolean hasWaitingList() { return !waitingList.isEmpty(); }
    public void setState(EventState state) { this.state = state; }

    /** Gives a free seat to the first person on the waiting list. */
    public void promoteFromWaitingList() {
        Participant next = waitingList.remove(0);
        attendees.add(next);
        publish("PROMOTED_FROM_WAITING_LIST", next);
    }

    // ------------------------------------------------------------------
    // Observer (Subject role)
    // ------------------------------------------------------------------

    @Override
    public void registerObserver(EventObserver o) {
        if (o != null && !observers.contains(o)) {
            observers.add(o);
        }
    }

    @Override
    public void removeObserver(EventObserver o) {
        observers.remove(o);
    }

    @Override
    public void notifyObservers() {
        for (EventObserver o : observers) {
            o.update(this, lastAction, lastParticipant);
        }
    }

    /** Records what changed and tells every observer. */
    public void publish(String action, Participant p) {
        this.lastAction = action;
        this.lastParticipant = p;
        notifyObservers();
    }

    // ------------------------------------------------------------------
    // Getters
    // ------------------------------------------------------------------

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDate() { return date; }
    public int getCapacity() { return capacity; }
    public int getAvailableSeats() { return capacity - attendees.size(); }
    public boolean isWaitingListAllowed() { return waitingListAllowed; }
    public String getStatus() { return state.getName(); }
    public RegistrationPolicy getPolicy() { return policy; }

    /** Strategy swapped at runtime by the admin. */
    public void setPolicy(RegistrationPolicy policy) {
        this.policy = policy;
        publish("POLICY_CHANGED", null);
    }

    public List<Participant> getAttendees() { return attendees; }
    public List<Participant> getWaitingList() { return waitingList; }
    public List<Participant> getCheckedIn() { return checkedIn; }
}
