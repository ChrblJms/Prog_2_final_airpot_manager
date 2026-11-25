import java.util.ArrayList;
import java.util.Locale;
import java.util.NoSuchElementException;

/**
 * Entry point and console menus (Figures 1, 2 and 11).
 * Main menu: 1 Operator, 2 Passenger, 0 Save and exit.
 */
public class AirportApp {

    private static final String STAFF_PIN = "0000";

    private AirportManager manager = new AirportManager(new Airport("Beirut Airport"));
    private final Input in = new Input();
    private final CsvManager csv = new CsvManager(in);

    public static void main(String[] args) {
        new AirportApp().run();
    }

    private OperationalReport report() {
        return new OperationalReport(manager);
    }

    public void run() {
        System.out.println("Airport Management System");
        if (!csv.loadAll(manager)) {
            System.out.println("Startup stopped.");
            return;
        }
        try {
            mainMenu();
        } catch (NoSuchElementException e) {
            System.out.println();
            System.out.println("Input closed, saving and exiting.");
            csv.saveAll(manager);
        }
    }

    /** Runs one menu action and reports which action failed instead of crashing. */
    private void act(String action, Runnable task) {
        try {
            task.run();
        } catch (Input.Cancelled e) {
            System.out.println(action + " cancelled, back to the menu.");
        } catch (NoSuchElementException e) {
            throw e;
        } catch (RuntimeException e) {
            System.out.println("Error in '" + action + "': " + e.getClass().getSimpleName()
                    + (e.getMessage() == null ? "" : " - " + e.getMessage()));
        }
    }

    // ---- main menu and login (Figure 2) --------------------------------

    private void mainMenu() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("=== MAIN MENU ===");
            System.out.println("1. Operator");
            System.out.println("2. Passenger");
            System.out.println("0. Save and exit");
            String choice = in.line("> ");
            switch (choice) {
                case "1" -> operatorLogin();
                case "2" -> passengerEntry();
                case "0" -> running = !exitFlow();
                default -> System.out.println("Error in menu: '" + choice + "' is not an option, choose 0, 1 or 2.");
            }
        }
        System.out.println("Program ends.");
    }

    /** Figure 11. Returns true when the program should end. */
    private boolean exitFlow() {
        if (!in.yesNo("Save data before exit?")) {
            return true;
        }
        if (csv.saveAll(manager)) {
            return true;
        }
        System.out.println("Warning: data was NOT saved.");
        return in.yesNo("Exit anyway?");
    }

    private void operatorLogin() {
        for (int tries = 1; tries <= 3; tries++) {
            String pin = in.line("Staff PIN: ");
            if (pin.equals(STAFF_PIN)) {
                operatorMenu();
                return;
            }
            System.out.println("Error in PIN: wrong PIN (" + tries + "/3).");
        }
        System.out.println("Too many wrong PINs, back to the main menu.");
    }

    private void passengerEntry() {
        System.out.println("1. Log in");
        System.out.println("2. Register");
        System.out.println("0. Back");
        String choice = in.line("> ");
        switch (choice) {
            case "1" -> {
                String id = in.line("Passenger ID: ");
                String passport = in.line("Passport number: ").toUpperCase();
                Passenger found = manager.findPassenger(id);
                if (found == null || !found.getPassportNo().equalsIgnoreCase(passport)) {
                    System.out.println("Error in login: ID and passport do not match a saved passenger.");
                    return;
                }
                System.out.println("Welcome, " + found.getFullName() + ".");
                passengerMenu(found);
            }
            case "2" -> {
                final Passenger[] created = new Passenger[1];
                act("Register", () -> created[0] = registerPassenger());
                if (created[0] != null) {
                    passengerMenu(created[0]);
                }
            }
            case "0" -> { }
            default -> System.out.println("Error in menu: '" + choice + "' is not an option.");
        }
    }

    private Passenger registerPassenger() {
        String name = in.name("Full name");
        String passport = in.passport("Passport number");
        String email = in.email("Email");
        String phone = in.phone("Phone");
        Passenger p = manager.registerPassenger(name, passport, email, phone);
        if (p == null) {
            System.out.println("Error: could not register - " + manager.getLastError());
            return null;
        }
        System.out.println("Registered. Your passenger ID is " + p.getPassengerId()
                + " (keep it, you need it to log in).");
        return p;
    }

    // ---- operator menu -------------------------------------------------

    private void operatorMenu() {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println();
            System.out.println("=== OPERATOR MENU ===");
            System.out.println(" 1. Add flight             8. Add passenger");
            System.out.println(" 2. Change flight aircraft 9. Delete passenger");
            System.out.println(" 3. Change departure time 10. List bookings");
            System.out.println(" 4. Assign gate           11. Cancel a booking");
            System.out.println(" 5. Change flight status  12. Check-in");
            System.out.println(" 6. Add airline           13. Open/close counter");
            System.out.println(" 7. Add / delete aircraft 14. Reports");
            System.out.println("15. Search                16. Save     17. Load");
            System.out.println(" 0. Log out");
            String choice = in.line("> ");
            switch (choice) {
                case "1" -> act("Add flight", this::addFlight);
                case "2" -> act("Change flight aircraft", this::changeAircraft);
                case "3" -> act("Change departure time", this::changeDeparture);
                case "4" -> act("Assign gate", this::assignGate);
                case "5" -> act("Change flight status", this::changeStatus);
                case "6" -> act("Add airline", this::addAirline);
                case "7" -> act("Aircraft", this::aircraftMenu);
                case "8" -> act("Add passenger", () -> registerPassenger());
                case "9" -> act("Delete passenger", this::deletePassenger);
                case "10" -> act("List bookings", this::listBookings);
                case "11" -> act("Cancel a booking", () -> cancelBooking(null));
                case "12" -> act("Check-in", this::checkIn);
                case "13" -> act("Open/close counter", this::toggleCounter);
                case "14" -> act("Reports", this::reportsMenu);
                case "15" -> act("Search", this::searchMenu);
                case "16" -> act("Save", () -> csv.saveAll(manager));
                case "17" -> act("Load", this::loadData);
                case "0" -> loggedIn = false;
                default -> System.out.println("Error in menu: '" + choice + "' is not an option, choose 0-17.");
            }
        }
    }

    private void listFleet() {
        System.out.println("Airlines: ");
        for (Airline a : manager.getAirlines()) {
            System.out.println("  " + a.getAirlineId() + "  " + a.getName());
        }
        System.out.println("Aircraft:");
        for (Aircraft a : manager.getAircraft()) {
            System.out.println("  " + a.getAircraftId() + "  " + a.getAirlineId() + "  " + a.getModel()
                    + "  seats " + a.getCapacity());
        }
    }

    private void addFlight() {
        listFleet();
        String airlineId = in.text("Airline ID");
        String aircraftId = in.text("Aircraft ID");
        String type = in.ask("Type (DOMESTIC, INTERNATIONAL, CHARTER)", s -> {
            String u = s.toUpperCase();
            if (!u.equals("DOMESTIC") && !u.equals("INTERNATIONAL") && !u.equals("CHARTER")) {
                throw new IllegalArgumentException("'" + s + "' is not DOMESTIC, INTERNATIONAL or CHARTER");
            }
            return u;
        });
        String destination = in.text("Destination");
        int departure = in.integer("Departure minute after midnight (30-1439)", 0, 100000);
        double price = in.decimal("Base price ($)", 0, 1_000_000);
        String gateId = in.optionalText("Gate ID");
        Flight f = manager.addFlight(type, airlineId, aircraftId, destination, departure, price, gateId);
        if (f == null) {
            System.out.println("Error: flight not created - " + manager.getLastError());
            return;
        }
        System.out.println("Flight " + f.getFlightId() + " created, departs " + Times.format(f.getDepartureMinute())
                + ", fare $" + CsvConvertible.money(f.calculateFare()) + ".");
    }

    private void changeAircraft() {
        String flightId = in.text("Flight ID");
        String aircraftId = in.text("New aircraft ID");
        if (manager.changeAircraft(flightId, aircraftId)) {
            System.out.println("Aircraft changed.");
        } else {
            System.out.println("Error: aircraft not changed - " + manager.getLastError());
        }
    }

    private void changeDeparture() {
        String flightId = in.text("Flight ID");
        int minute = in.integer("New departure minute (30-1439)", 0, 100000);
        if (manager.changeDeparture(flightId, minute)) {
            System.out.println("Departure changed to " + Times.format(minute) + ".");
        } else {
            System.out.println("Error: departure not changed - " + manager.getLastError());
        }
    }

    private void assignGate() {
        System.out.println("Gates:");
        for (Gate g : manager.getGates()) {
            System.out.println("  " + g.getGateId() + "  " + g.getTerminalName() + "  " + g.getLabel());
        }
        String flightId = in.text("Flight ID");
        String gateId = in.text("Gate ID");
        if (manager.assignGate(flightId, gateId)) {
            System.out.println("Gate " + gateId + " assigned to " + flightId + ".");
        } else {
            System.out.println("Error: gate not assigned - " + manager.getLastError());
        }
    }

    private void changeStatus() {
        String flightId = in.text("Flight ID");
        FlightStatus next = in.ask("New status (SCHEDULED, BOARDING, DEPARTED, CANCELLED)", s -> {
            try {
                return FlightStatus.valueOf(s.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("'" + s + "' is not a flight status");
            }
        });
        if (manager.changeStatus(flightId, next)) {
            System.out.println("Flight " + flightId + " is now " + next + ".");
        } else {
            System.out.println("Error: status not changed - " + manager.getLastError());
        }
    }

    private void addAirline() {
        Airline a = manager.addAirline(in.text("Airline name"));
        if (a == null) {
            System.out.println("Error: airline not added - " + manager.getLastError());
        } else {
            System.out.println("Airline added with ID " + a.getAirlineId() + ".");
        }
    }

    private void aircraftMenu() {
        System.out.println("1. Add passenger aircraft");
        System.out.println("2. Add cargo aircraft");
        System.out.println("3. Delete aircraft");
        System.out.println("0. Back");
        String choice = in.line("> ");
        switch (choice) {
            case "1" -> {
                listFleet();
                String airlineId = in.text("Airline ID");
                String model = in.text("Model");
                int rows = in.integer("Rows (1-40)", -1000, 1000);
                int seats = in.integer("Seats per row (1-6)", -1000, 1000);
                Aircraft a = manager.addPassengerAircraft(airlineId, model, rows, seats);
                System.out.println(a == null ? "Error: aircraft not added - " + manager.getLastError()
                        : "Aircraft added with ID " + a.getAircraftId() + " (" + a.getCapacity() + " seats).");
            }
            case "2" -> {
                listFleet();
                String airlineId = in.text("Airline ID");
                String model = in.text("Model");
                double kg = in.decimal("Cargo capacity (kg)", -1e9, 1e9);
                Aircraft a = manager.addCargoAircraft(airlineId, model, kg);
                System.out.println(a == null ? "Error: aircraft not added - " + manager.getLastError()
                        : "Cargo aircraft added with ID " + a.getAircraftId() + ".");
            }
            case "3" -> {
                listFleet();
                String id = in.text("Aircraft ID");
                System.out.println(manager.deleteAircraft(id) ? "Aircraft deleted."
                        : "Error: aircraft not deleted - " + manager.getLastError());
            }
            case "0" -> { }
            default -> System.out.println("Error in menu: '" + choice + "' is not an option.");
        }
    }

    private void deletePassenger() {
        for (Passenger p : manager.getPassengers()) {
            System.out.println("  " + p.getPassengerId() + "  " + p.getFullName());
        }
        String id = in.text("Passenger ID");
        System.out.println(manager.deletePassenger(id) ? "Passenger deleted."
                : "Error: passenger not deleted - " + manager.getLastError());
    }

    private void listBookings() {
        if (manager.getBookings().isEmpty()) {
            System.out.println("No bookings.");
            return;
        }
        for (Booking b : manager.getBookings()) {
            System.out.println(describe(b));
        }
    }

    private String describe(Booking b) {
        return b.getBookingId() + "  " + b.getFlight().getFlightId() + " to " + b.getFlight().getDestination()
                + "  seat " + b.getSeat().getLabel() + "  " + b.getPassenger().getFullName()
                + "  $" + CsvConvertible.money(b.getFare())
                + "  " + (b.isActive() ? "ACTIVE" : "CANCELLED")
                + (b.isCheckedIn() ? ", checked in" : "");
    }

    /** requesterId null = staff. */
    private void cancelBooking(String requesterId) {
        String bookingId = in.text("Booking ID");
        if (manager.cancelBooking(bookingId, requesterId)) {
            System.out.println("Booking cancelled and the seat is free again.");
        } else {
            System.out.println("Error: not cancelled - " + manager.getLastError());
        }
    }

    // ---- check-in (Figure 7) -------------------------------------------

    private void toggleCounter() {
        for (CheckInCounter c : manager.getCounters()) {
            System.out.println("  " + c.getCounterId() + "  " + (c.isOpen() ? "OPEN" : "closed"));
        }
        String id = in.text("Counter ID");
        for (CheckInCounter c : manager.getCounters()) {
            if (c.getCounterId().equals(id)) {
                if (c.isOpen()) {
                    c.close();
                } else {
                    c.open();
                }
                System.out.println("Counter " + id + " is now " + (c.isOpen() ? "OPEN" : "closed") + ".");
                return;
            }
        }
        System.out.println("Error: no counter '" + id + "'.");
    }

    private void checkIn() {
        for (CheckInCounter c : manager.getCounters()) {
            System.out.println("  " + c.getCounterId() + "  " + (c.isOpen() ? "OPEN" : "closed"));
        }
        String counterId = in.text("Counter ID");
        CheckInCounter counter = null;
        for (CheckInCounter c : manager.getCounters()) {
            if (c.getCounterId().equals(counterId)) {
                counter = c;
            }
        }
        if (counter == null) {
            System.out.println("Error: no counter '" + counterId + "'.");
            return;
        }
        String bookingId = in.text("Booking ID");
        Booking booking = manager.checkInPrecheck(bookingId, counter);
        if (booking == null) {
            System.out.println("Error: check-in rejected - " + manager.getLastError());
            return;
        }
        ArrayList<Double> weights = new ArrayList<>();
        do {
            weights.add(in.decimal("Weight of bag " + (weights.size() + 1) + " (kg, 0-32)", 0, Baggage.MAX_KG));
        } while (in.yesNo("Another bag?"));
        BoardingPass pass = manager.checkIn(booking, weights, Times.now());
        System.out.println("Check-in complete. Bag fees: $" + CsvConvertible.money(booking.getBaggageFees()));
        pass.print();
    }

    // ---- reports and search (Figures 8 and 9) --------------------------

    private Flight askFlight() {
        String id = in.text("Flight ID");
        Flight f = manager.findFlight(id);
        if (f == null) {
            System.out.println("No flight found with ID '" + id + "'.");
        }
        return f;
    }

    private void reportsMenu() {
        System.out.println("1. Departure board");
        System.out.println("2. Passenger manifest");
        System.out.println("3. Available seats");
        System.out.println("4. Occupancy percentage");
        System.out.println("5. Totals (active fares and bag fees)");
        System.out.println("0. Back");
        String choice = in.line("> ");
        switch (choice) {
            case "1" -> report().departureBoard();
            case "2" -> {
                Flight f = askFlight();
                if (f != null) {
                    report().manifest(f);
                }
            }
            case "3" -> {
                Flight f = askFlight();
                if (f != null) {
                    report().availableSeats(f);
                }
            }
            case "4" -> {
                Flight f = askFlight();
                if (f != null) {
                    System.out.println(String.format(Locale.US, "Occupancy of %s: %.1f%%",
                            f.getFlightId(), report().occupancy(f)));
                }
            }
            case "5" -> {
                Flight f = askFlight();
                if (f != null) {
                    report().printTotals(f);
                }
            }
            case "0" -> { }
            default -> System.out.println("Error in menu: '" + choice + "' is not an option.");
        }
    }

    private void searchMenu() {
        System.out.println("1. Find flight by ID");
        System.out.println("2. Find flights by destination (and earliest time)");
        System.out.println("3. Departure board from a time (binary search)");
        System.out.println("0. Back");
        String choice = in.line("> ");
        switch (choice) {
            case "1" -> {
                Flight f = manager.findFlight(in.text("Flight ID"));
                if (f == null) {
                    System.out.println("No flight found.");
                } else {
                    report().printBoard(new Flight[] {f}, 0);
                }
            }
            case "2" -> {
                String destination = in.text("Destination");
                int earliest = in.integer("Earliest departure minute (0-1439)", 0, 1439);
                ArrayList<Flight> found = manager.findFlight(destination, earliest);
                if (found.isEmpty()) {
                    System.out.println("No flight found.");
                } else {
                    report().printBoard(found.toArray(new Flight[0]), 0);
                }
            }
            case "3" -> {
                int time = in.integer("From minute after midnight (0-1439)", 0, 1439);
                Flight[] sorted = manager.sortedSnapshot();
                int index = manager.firstIndexFrom(sorted, time);
                if (index < 0) {
                    System.out.println("No flight found at or after " + Times.format(time) + ".");
                } else {
                    System.out.println("First flight at or after " + Times.format(time) + " is at index " + index + ".");
                    report().printBoard(sorted, index);
                }
            }
            case "0" -> { }
            default -> System.out.println("Error in menu: '" + choice + "' is not an option.");
        }
    }

    private void loadData() {
        if (!in.yesNo("Replace the current data with the saved files?")) {
            return;
        }
        AirportManager fresh = new AirportManager(new Airport("Beirut Airport"));
        if (csv.loadAll(fresh)) {
            manager = fresh;
        } else {
            System.out.println("Load cancelled, current data kept.");
        }
    }

    // ---- passenger menu ------------------------------------------------

    private void passengerMenu(Passenger me) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println();
            System.out.println("=== PASSENGER MENU (" + me.getFullName() + ") ===");
            System.out.println("1. Departure board");
            System.out.println("2. Search");
            System.out.println("3. Free seats");
            System.out.println("4. Book a seat");
            System.out.println("5. My bookings");
            System.out.println("6. Cancel my booking");
            System.out.println("0. Log out");
            String choice = in.line("> ");
            switch (choice) {
                case "1" -> act("Departure board", () -> report().departureBoard());
                case "2" -> act("Search", this::searchMenu);
                case "3" -> act("Free seats", () -> {
                    Flight f = askFlight();
                    if (f != null) {
                        report().availableSeats(f);
                    }
                });
                case "4" -> act("Book a seat", () -> bookSeat(me));
                case "5" -> act("My bookings", () -> {
                    ArrayList<Booking> mine = manager.bookingsOfPassenger(me.getPassengerId());
                    if (mine.isEmpty()) {
                        System.out.println("You have no bookings.");
                    }
                    for (Booking b : mine) {
                        System.out.println(describe(b));
                    }
                });
                case "6" -> act("Cancel my booking", () -> cancelBooking(me.getPassengerId()));
                case "0" -> loggedIn = false;
                default -> System.out.println("Error in menu: '" + choice + "' is not an option, choose 0-6.");
            }
        }
    }

    private void bookSeat(Passenger me) {
        report().departureBoard();
        String flightId = in.text("Flight ID");
        Flight f = manager.findFlight(flightId);
        if (f != null) {
            report().availableSeats(f);
        }
        String label = in.text("Seat (e.g. 3B)").toUpperCase();
        Booking b = manager.bookSeat(me.getPassengerId(), flightId, label);
        if (b == null) {
            System.out.println("Error: booking rejected - " + manager.getLastError());
            return;
        }
        System.out.println("Booked " + b.getBookingId() + ": " + flightId + " seat " + label
                + ", fare $" + CsvConvertible.money(b.getFare()));
    }
}
