# Design Report — Bousla Summit Event Management

CSE336s Software Design Patterns · Fall 2026 · **Scenario B: Campus Event Management**

## 1. Problem overview

Bousla Summit is a free summit for high-school students. Our live website (Next.js) handles registration, QR tickets, staff check-in and an admin dashboard. For this course we rebuilt its **core ticketing logic as a small Java console application** so each design decision is visible in plain Java.

The application:

- keeps events (ID, title, date, capacity, status, available seats) and participants (students, parents, staff), loaded as sample data in memory;
- registers a participant for an event and cancels a registration;
- puts people on a **waiting list** when an event is full, and promotes the first person when a seat is released;
- applies **two eligibility policies** ("High-school students only" and "Open to everyone"), which an admin can switch at runtime;
- informs **three independent components** (e-mail, audit log, capacity dashboard) whenever registrations or seats change;
- rejects invalid operations: duplicate registration, ineligible participant, full event with no waiting list, closed registration, invalid cancellation, double check-in, and actions the user's role does not allow.

## 2. Six design problems and the patterns chosen

| # | Design problem | Pattern | Why this pattern |
|---|---|---|---|
| 1 | Input/output code and business rules must not be mixed, so the console could later become a GUI without touching the rules. | **MVC** | The View only prints, the Controller only turns requests into calls, the Model holds all rules. |
| 2 | Who may register changes from event to event (summit = high-school only; open day = anyone), and the admin must change it without editing `Event`. | **Strategy** | Each rule is a class behind `RegistrationPolicy`; `Event` delegates to whichever one it holds. Adding a new rule = one new class. |
| 3 | When a registration or seat count changes, several unrelated parts must react (send e-mail, write audit log, update the dashboard), and more may be added later. | **Observer** | `Event` notifies a list of `EventObserver`s without knowing their concrete types. Each observer decides its own reaction. |
| 4 | The same request behaves differently depending on the event's situation: `register` books a seat when OPEN, adds to the waiting list when FULL, and is refused when CLOSED. Big `if/else` chains on a status field would grow with each new status. | **State** | Each status is a class (`OpenState`, `FullState`, `ClosedState`) that implements the behaviour and the transitions. |
| 5 | Some operations are restricted: check-in needs STAFF, closing registration or changing policy needs ADMIN. The permission checks should not be mixed into the business code. | **Proxy** (protection proxy) | `AccessControlProxy` implements the same `EventService` interface, checks the role, then forwards to the real service. The Controller cannot tell the two apart. |
| 6 | One user action involves many objects: find the participant and the event, check the policy, run the state, attach observers. The Controller should not know all of that. | **Facade** | `TicketingFacade` offers simple calls like `register("P1", "E1")` and hides the subsystem. |

Breadth condition: State and Proxy are both from the required list (Command, State, Proxy, Adapter, Template Method, Composite, Iterator). Facade is the third additional pattern.

## 3. Mapping of pattern roles to classes

| Pattern | Role | Class (package `bousla…`) |
|---|---|---|
| MVC | Model | `model.Event`, `model.Participant`, `service.TicketingFacade` (+ state, policy, observer packages) |
| | View | `view.ConsoleView` |
| | Controller | `controller.EventController` |
| Strategy | Context | `model.Event` (field `policy`) |
| | Strategy | `model.policy.RegistrationPolicy` |
| | Concrete strategies | `HighSchoolOnlyPolicy`, `OpenToAllPolicy` |
| Observer | Subject | `model.observer.EventSubject` |
| | Concrete subject | `model.Event` (`registerObserver`, `notifyObservers`, `publish`) |
| | Observer | `model.observer.EventObserver` |
| | Concrete observers | `EmailNotifier`, `AuditLog`, `CapacityMonitor` |
| State | Context | `model.Event` (field `state`) |
| | State | `model.state.EventState` |
| | Concrete states | `OpenState`, `FullState`, `ClosedState` |
| Proxy | Subject | `service.EventService` |
| | Proxy | `service.AccessControlProxy` |
| | Real subject | `service.TicketingFacade` |
| Facade | Facade | `service.TicketingFacade` |
| | Subsystem | `Event`, `Participant`, `EventState`s, `RegistrationPolicy`s, observers |

### UML diagrams

Full class diagram: `images/full_class_diagram.png`. Per pattern: `images/mvc.png`, `strategy.png`, `observer.png`, `state_classes.png`, `state_machine.png`, `proxy.png`, `facade.png` (source: `uml.puml`).

![Full class diagram](images/full_class_diagram.png)

### How the patterns work together (one `register` call)

```
EventController.register("P4","E1")          MVC: Controller
  -> AccessControlProxy.register(...)        Proxy: no role needed, forwards
     -> TicketingFacade.register(...)        Facade: finds P4 and E1
        -> Event.register(P4)
           -> policy.checkEligibility(P4)    Strategy
           -> state.register(event, P4)      State: FULL -> waiting list
              -> event.publish("WAITLISTED") Observer: e-mail, audit, dashboard
  <- View shows OK / ERROR                   MVC: View
```

## 4. Same ideas on the live Bousla website (for the prototype demo)

| Java pattern | Where to show it on the live site / in the Next.js code |
|---|---|
| MVC | React components only render (View); server actions in `src/app/actions/*` handle the request (Controller); `src/lib/services/*` + Postgres hold the rules (Model). |
| Strategy | The registration form asks for the school year (`schoolYear` in `src/lib/validation.ts`); the Java policies show how that eligibility rule can be swapped. |
| Observer | After registering, the student gets the ticket e-mail (e-mail outbox + cron worker) **and** the action appears in **Admin → Audit log** and the dashboard counts — independent reactions to one change. |
| State | **Admin → Settings**: registration open/closed and capacity. `src/lib/services/events.ts` returns `closed`, `not_yet`, `sold_out` or open, and the public page behaves differently in each. |
| Proxy | `/admin` pages need the admin role, `/staff/scan` needs staff (`authorize(role)` in `src/lib/services/auth.ts`; `src/proxy.ts` runs before every request). Try opening `/admin` as a student. |
| Facade | `registerStudent()` in `src/lib/services/registration.ts`: one call hides ticket-token generation, hashing, encryption and the database function that checks capacity, creates the ticket and queues the e-mail. |

Note: the website does not have a waiting list (out of scope there). The Java version adds it because Scenario B requires it.

## 5. How to run the demo

1. NetBeans → **File → Open Project** → select the `BouslaEvents` folder (it is a Maven project; NetBeans opens it directly).
2. Press **Run Project (F6)**. `bousla.Main` runs.
3. The scripted demo prints 15 numbered steps (sequence in `README.md`). At the end type `y` to try the interactive menu, or `n` to exit.

Java version: JDK 11 or newer (compiled with `release 11`).

## 6. Team contributions

| Member | ID | Contribution |
|---|---|---|
| _Name 1_ | _ID_ | _e.g. Model + State pattern_ |
| _Name 2_ | _ID_ | _e.g. Strategy + Observer_ |
| _Name 3_ | _ID_ | _e.g. Proxy + Facade_ |
| _Name 4_ | _ID_ | _e.g. MVC View/Controller + demo_ |
| _Name 5_ | _ID_ | _e.g. UML + report_ |
