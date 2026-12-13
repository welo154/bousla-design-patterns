# Bousla Summit — Campus Event Management (Java / NetBeans)

| | |
|---|---|
| Course | CSE336s Software Design Patterns, Fall 2026 |
| Team ID | _fill in_ |
| Members | _fill in_ |
| Scenario | **B — Campus Event Management** |
| Java | JDK 11 or newer (tested on OpenJDK 27 with `--release 11`) |
| Patterns | MVC, Strategy, Observer, **State**, **Proxy**, Facade |

## Folder contents

```
design-patterns-java/
  BouslaEvents/            NetBeans (Maven) project, main class bousla.Main
    src/main/java/bousla/
      Main.java                  sample data + scripted demo
      controller/EventController MVC Controller
      view/ConsoleView           MVC View
      model/Event, Participant   MVC Model
      model/state/               State:    EventState, OpenState, FullState, ClosedState
      model/policy/              Strategy: RegistrationPolicy, HighSchoolOnlyPolicy, OpenToAllPolicy
      model/observer/            Observer: EventSubject, EventObserver, EmailNotifier, AuditLog, CapacityMonitor
      service/                   Proxy + Facade: EventService, AccessControlProxy, TicketingFacade
  docs/
    uml.puml                 full class diagram + one diagram per pattern (PlantUML)
    DESIGN_REPORT.md         design report
```

## Run

**IntelliJ IDEA:** File → Open → choose the `BouslaEvents` folder (or its `pom.xml`) → Open as Project. Set the Project SDK to JDK 11+ (File → Project Structure → Project), then open `src/main/java/bousla/Main.java` and click the green ▶ next to `main`.

**NetBeans:** File → Open Project → choose `BouslaEvents` → Run Project (F6).

**Command line (no Maven needed):**

```powershell
cd BouslaEvents
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out bousla.Main
```

**Ant project instead of Maven?** Create a new "Java with Ant → Java Application" project with no main class, then copy the `bousla` folder into its `src` folder and set the main class to `bousla.Main`.

## Sample data

| ID | Event | Capacity | Waiting list | Policy |
|---|---|---|---|---|
| E1 | Bousla Summit 2027 (2027-02-05) | 3 | yes | High-school students only |
| E2 | Engineering Majors Workshop | 1 | no | Open to everyone |

Participants: P1 Mariam (grade 11), P2 Omar (12), P3 Youssef (10), P4 Salma (11), P5 Nadia (parent), P6 Karim (grade 9).

## Demo sequence (printed by `Main`)

| Step | What happens | Pattern shown |
|---|---|---|
| 1 | List events | MVC |
| 2 | P1, P2 register for E1; e-mail + audit + "1 seat left" | Observer |
| 3 | P1 registers again → refused | invalid case |
| 4 | Parent P5 and grade-9 P6 refused | Strategy (High-school only) |
| 5 | P3 takes last seat → E1 becomes FULL; P4 goes to waiting list | State |
| 6 | E2 full with no waiting list → refused | State + invalid case |
| 7 | STUDENT tries to change policy / close registration → access denied | Proxy |
| 8 | ADMIN switches E1 to "Open to everyone"; P5 now accepted (waiting list) | Strategy at runtime |
| 9 | P2 cancels → P4 promoted from waiting list | State + Observer |
| 10 | P2 cancels again → refused | invalid case |
| 11 | STUDENT check-in denied; STAFF checks in P1; double check-in and no-ticket refused | Proxy |
| 12 | ADMIN closes E1; registration refused; P3 cancels (seat stays free) | State (CLOSED) |
| 13 | ADMIN re-opens; free seat goes to P5 from waiting list → FULL | State |
| 14 | Final event table | MVC |
| 15 | Audit log (admin only) | Observer + Proxy |

After step 15 type `y` for the interactive menu (switch role with option 10).
