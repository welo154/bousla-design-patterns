package bousla.view;

import bousla.model.Event;
import bousla.model.Participant;
import java.util.List;

/**
 * MVC pattern - View.
 * Only prints. It never changes the model and has no business rules.
 */
public class ConsoleView {

    public void showStep(String text) {
        System.out.println();
        System.out.println("=== " + text + " ===");
    }

    public void showSuccess(String text) {
        System.out.println("OK    " + text);
    }

    public void showError(String text) {
        System.out.println("ERROR " + text);
    }

    public void showEvents(List<Event> events) {
        System.out.println("+------+------------------------------+------------+---------+-------+---------+---------+---------------------------+");
        System.out.println("| ID   | Title                        | Date       | Status  | Seats | Free    | Waiting | Policy                    |");
        System.out.println("+------+------------------------------+------------+---------+-------+---------+---------+---------------------------+");
        for (Event e : events) {
            System.out.printf("| %-4s | %-28s | %-10s | %-7s | %5d | %7d | %7d | %-25s |%n",
                    e.getId(), e.getTitle(), e.getDate(), e.getStatus(), e.getCapacity(),
                    e.getAvailableSeats(), e.getWaitingList().size(), e.getPolicy().getName());
        }
        System.out.println("+------+------------------------------+------------+---------+-------+---------+---------+---------------------------+");
    }

    public void showEventDetails(Event e) {
        System.out.println(e.getTitle() + " [" + e.getStatus() + "] "
                + (e.getCapacity() - e.getAvailableSeats()) + "/" + e.getCapacity() + " seats taken");
        System.out.println("  Attendees:");
        for (Participant p : e.getAttendees()) {
            String inside = e.getCheckedIn().contains(p) ? "  (checked in)" : "";
            System.out.println("    - " + p + inside);
        }
        System.out.println("  Waiting list:");
        int n = 1;
        for (Participant p : e.getWaitingList()) {
            System.out.println("    " + n + ". " + p);
            n++;
        }
    }

    public void showAuditLog(List<String> lines) {
        for (String line : lines) {
            System.out.println("  " + line);
        }
    }

    public void showMenu(String role) {
        System.out.println();
        System.out.println("Signed in as " + role);
        System.out.println(" 1) View events          2) View event details");
        System.out.println(" 3) Register             4) Cancel registration");
        System.out.println(" 5) Check in (staff)     6) Close registration (admin)");
        System.out.println(" 7) Open registration (admin)");
        System.out.println(" 8) Change policy (admin)  9) Audit log (admin)");
        System.out.println(" 10) Switch role         0) Exit");
        System.out.print("Choice: ");
    }

    public void ask(String question) {
        System.out.print(question);
    }
}
