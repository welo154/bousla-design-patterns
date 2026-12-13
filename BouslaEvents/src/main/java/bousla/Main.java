package bousla;

import bousla.controller.EventController;
import bousla.model.Event;
import bousla.model.Participant;
import bousla.model.policy.HighSchoolOnlyPolicy;
import bousla.model.policy.OpenToAllPolicy;
import bousla.service.AccessControlProxy;
import bousla.service.TicketingFacade;
import bousla.view.ConsoleView;
import java.util.Scanner;

/**
 * Bousla Summit - Campus Event Management (CSE336s, Scenario B).
 * Runs a fixed demonstration in which every pattern is exercised,
 * then offers an optional interactive menu.
 */
public class Main {

    public static void main(String[] args) {

        // ---------- build the system ----------
        TicketingFacade facade = new TicketingFacade();             // Facade (+ real subject)
        AccessControlProxy proxy = new AccessControlProxy(facade);  // Proxy
        ConsoleView view = new ConsoleView();                       // MVC View
        EventController controller = new EventController(proxy, view); // MVC Controller

        // ---------- sample data (loaded directly, before anyone signs in) ----------
        facade.addEvent(new Event("E1", "Bousla Summit 2027", "2027-02-05", 3, true,
                new HighSchoolOnlyPolicy()));
        facade.addEvent(new Event("E2", "Engineering Majors Workshop", "2027-02-05", 1, false,
                new OpenToAllPolicy()));

        facade.addParticipant(new Participant("P1", "Mariam Adel", "STUDENT", 11));
        facade.addParticipant(new Participant("P2", "Omar Hassan", "STUDENT", 12));
        facade.addParticipant(new Participant("P3", "Youssef Ali", "STUDENT", 10));
        facade.addParticipant(new Participant("P4", "Salma Tarek", "STUDENT", 11));
        facade.addParticipant(new Participant("P5", "Nadia Fouad", "PARENT", 0));
        facade.addParticipant(new Participant("P6", "Karim Sami", "STUDENT", 9));

        runDemo(controller, view);

        // ---------- optional interactive mode ----------
        Scanner in = new Scanner(System.in);
        view.ask("\nTry it yourself in the interactive menu? (y/n): ");
        if (in.hasNextLine() && in.nextLine().trim().equalsIgnoreCase("y")) {
            controller.runMenu(in);
        }
        System.out.println("Bye.");
    }

    private static void runDemo(EventController c, ConsoleView view) {

        view.showStep("1. Events at start (MVC: Controller asks Model, View prints)");
        c.showEvents();

        view.showStep("2. Students register for E1 (capacity 3) - Observer: e-mail + audit + dashboard");
        c.login("STUDENT");
        c.register("P1", "E1");
        c.register("P2", "E1");

        view.showStep("3. Invalid: duplicate registration");
        c.register("P1", "E1");

        view.showStep("4. Strategy 'High-school students only': parent and grade 9 are refused");
        c.register("P5", "E1");
        c.register("P6", "E1");

        view.showStep("5. State OPEN -> FULL, then FULL puts the next student on the waiting list");
        c.register("P3", "E1");
        c.register("P4", "E1");
        c.showEvents();

        view.showStep("6. Invalid: E2 is full and has no waiting list");
        c.register("P1", "E2");
        c.register("P2", "E2");

        view.showStep("7. Proxy: a STUDENT tries admin actions");
        c.changePolicy("E1", new OpenToAllPolicy());
        c.closeRegistration("E1");

        view.showStep("8. ADMIN swaps the Strategy at runtime -> parent is now accepted (waiting list)");
        c.login("ADMIN");
        c.changePolicy("E1", new OpenToAllPolicy());
        c.register("P5", "E1");

        view.showStep("9. Cancel a registration -> seat released -> first on waiting list promoted");
        c.cancel("P2", "E1");
        c.showEvent("E1");

        view.showStep("10. Invalid cancellation (P2 has no registration any more)");
        c.cancel("P2", "E1");

        view.showStep("11. Proxy: check-in at the door needs STAFF");
        c.login("STUDENT");
        c.checkIn("P1", "E1");
        c.login("STAFF");
        c.checkIn("P1", "E1");
        c.checkIn("P1", "E1");   // invalid: already inside
        c.checkIn("P6", "E1");   // invalid: no ticket

        view.showStep("12. State CLOSED: admin closes registration, nobody can register");
        c.login("ADMIN");
        c.closeRegistration("E1");
        c.register("P6", "E1");
        c.cancel("P3", "E1");    // seat freed while closed, nobody promoted yet
        c.closeRegistration("E1"); // invalid: already closed

        view.showStep("13. State CLOSED -> FULL: re-opening gives the free seat to the waiting list");
        c.openRegistration("E1");
        c.showEvent("E1");

        view.showStep("14. Final state of all events");
        c.showEvents();

        view.showStep("15. Audit log (admin only, filled by the AuditLog observer)");
        c.showAuditLog();
    }
}
