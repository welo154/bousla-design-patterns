package bousla.controller;

import bousla.model.policy.HighSchoolOnlyPolicy;
import bousla.model.policy.OpenToAllPolicy;
import bousla.model.policy.RegistrationPolicy;
import bousla.service.AccessControlProxy;
import bousla.service.EventService;
import bousla.view.ConsoleView;
import java.util.Scanner;

/**
 * MVC pattern - Controller.
 * Takes the user's request, calls the model (through the EventService
 * interface) and tells the View what to show. Errors from the model
 * are caught here and shown by the View.
 */
public class EventController {

    private EventService service;        // the model, seen through its interface
    private AccessControlProxy session;  // same object, used only to sign in as a role
    private ConsoleView view;

    public EventController(AccessControlProxy proxy, ConsoleView view) {
        this.service = proxy;
        this.session = proxy;
        this.view = view;
    }

    public void login(String role) {
        session.setCurrentRole(role);
        view.showSuccess("Signed in as " + role);
    }

    public void showEvents() {
        view.showEvents(service.getEvents());
    }

    public void showEvent(String eventId) {
        try {
            view.showEventDetails(service.getEvent(eventId));
        } catch (RuntimeException ex) {
            view.showError(ex.getMessage());
        }
    }

    public void register(String participantId, String eventId) {
        try {
            service.register(participantId, eventId);
            view.showSuccess("Request handled: " + participantId + " -> " + eventId);
        } catch (RuntimeException ex) {
            view.showError(ex.getMessage());
        }
    }

    public void cancel(String participantId, String eventId) {
        try {
            service.cancel(participantId, eventId);
            view.showSuccess("Cancelled: " + participantId + " from " + eventId);
        } catch (RuntimeException ex) {
            view.showError(ex.getMessage());
        }
    }

    public void checkIn(String participantId, String eventId) {
        try {
            service.checkIn(participantId, eventId);
            view.showSuccess("Entry approved for " + participantId);
        } catch (RuntimeException ex) {
            view.showError(ex.getMessage());
        }
    }

    public void closeRegistration(String eventId) {
        try {
            service.closeRegistration(eventId);
            view.showSuccess("Registration closed for " + eventId);
        } catch (RuntimeException ex) {
            view.showError(ex.getMessage());
        }
    }

    public void openRegistration(String eventId) {
        try {
            service.openRegistration(eventId);
            view.showSuccess("Registration opened for " + eventId);
        } catch (RuntimeException ex) {
            view.showError(ex.getMessage());
        }
    }

    public void changePolicy(String eventId, RegistrationPolicy policy) {
        try {
            service.changePolicy(eventId, policy);
            view.showSuccess(eventId + " policy is now: " + policy.getName());
        } catch (RuntimeException ex) {
            view.showError(ex.getMessage());
        }
    }

    public void showAuditLog() {
        try {
            view.showAuditLog(service.getAuditLog());
        } catch (RuntimeException ex) {
            view.showError(ex.getMessage());
        }
    }

    /** Simple interactive menu (optional, after the scripted demo). */
    public void runMenu(Scanner in) {
        while (true) {
            view.showMenu(session.getCurrentRole());
            String choice = in.nextLine().trim();
            if (choice.equals("0")) {
                return;
            } else if (choice.equals("1")) {
                showEvents();
            } else if (choice.equals("2")) {
                showEvent(read(in, "Event ID: "));
            } else if (choice.equals("3")) {
                register(read(in, "Participant ID: "), read(in, "Event ID: "));
            } else if (choice.equals("4")) {
                cancel(read(in, "Participant ID: "), read(in, "Event ID: "));
            } else if (choice.equals("5")) {
                checkIn(read(in, "Participant ID: "), read(in, "Event ID: "));
            } else if (choice.equals("6")) {
                closeRegistration(read(in, "Event ID: "));
            } else if (choice.equals("7")) {
                openRegistration(read(in, "Event ID: "));
            } else if (choice.equals("8")) {
                String eventId = read(in, "Event ID: ");
                String p = read(in, "1 = High-school only, 2 = Open to everyone: ");
                changePolicy(eventId, p.equals("2") ? new OpenToAllPolicy() : new HighSchoolOnlyPolicy());
            } else if (choice.equals("9")) {
                showAuditLog();
            } else if (choice.equals("10")) {
                login(read(in, "Role (STUDENT / STAFF / ADMIN): ").toUpperCase());
            } else {
                view.showError("Unknown choice");
            }
        }
    }

    private String read(Scanner in, String question) {
        view.ask(question);
        return in.nextLine().trim();
    }
}
