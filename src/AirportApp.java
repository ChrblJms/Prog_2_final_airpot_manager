import java.util.ArrayList;
import java.util.NoSuchElementException;

/**
 * Entry point of the Airport Management System.
 * Starts AirportManager and CsvManager and runs a console menu.
 */
public class AirportApp {

    private static Airport airport;
    private static AirportManager manager;
    private static CsvManager csv;
    private static CheckInCounter counter;
    private static final Input in = new Input();
    private static int nextBookingNumber = 1;

    public static void main(String[] args) {
        System.out.println("Airport Management System starting...");
        airport = new Airport("BEY", "Beirut Airport", 10);
        manager = new AirportManager(airport);
        csv = new CsvManager(airport, manager);

        if (!csv.loadAll()) {
            System.out.println("No saved data, starting with demo data.");
            setup();
        }
        counter = airport.getTerminals().get(0).getCounters().get(0);
        nextBookingNumber = manager.getBookings().size() + 1;

        try {
            boolean running = true;
            while (running) {
                printMenu();
                String choice = in.menuChoice();
                switch (choice) {
                    case "1" -> run("Departure board", AirportApp::showDepartureBoard);
                    case "2" -> run("Book a passenger", AirportApp::bookPassenger);
                    case "3" -> run("Check in a passenger", AirportApp::checkIn);
                    case "4" -> run("Advance time", AirportApp::advanceTime);
                    case "5" -> run("Financial summary",
                            () -> manager.generateReport(manager.getBaggage()).printFinancialSummary());
                    case "6" -> run("Save to CSV", () -> csv.saveAll());
                    case "7" -> run("Add a flight", AirportApp::addFlight);
                    case "8" -> run("Cancel a booking", AirportApp::cancelBooking);
                    case "9" -> run("Passenger manifest", AirportApp::showManifest);
                    case "0" -> running = false;
                    default -> System.out.println("Error in menu: '" + choice
                            + "' is not an option, choose 0-9.");
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println();
            System.out.println("Input closed, saving and exiting.");
        }
        csv.saveAll();
        System.out.println("Goodbye.");
    }

    /** Runs one menu action and reports which action failed instead of crashing. */
    private static void run(String action, Runnable task) {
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

    private static void setup() {
        Terminal terminal = new Terminal("T1", "Main Terminal");
        terminal.addGate(new Gate("G1", "T1"));
        terminal.addGate(new Gate("G2", "T1"));
        terminal.addCounter(new CheckInCounter("C1", "T1"));
        airport.addTerminal(terminal);

        Airline airline = new Airline("LB", "Cedar Air");
        manager.addAirline(airline);
        PassengerAircraft plane = new PassengerAircraft("A1", "A320", 10, 6, true);
        airline.addAircraft(plane);

        manager.scheduleFlight(new DomesticFlight("LB100", airline, "Tripoli", plane, 600, 100, "LB", 0.10));
        manager.scheduleFlight(new InternationalFlight("LB200", airline, "Paris", plane, 500, 300, 50, true, "France"));
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("--- Menu (time " + airport.getCurrentOperatingMinute() + ") ---");
        System.out.println("1. Departure board");
        System.out.println("2. Book a passenger");
        System.out.println("3. Check in a passenger");
        System.out.println("4. Advance time");
        System.out.println("5. Financial summary");
        System.out.println("6. Save to CSV");
        System.out.println("7. Add a flight");
        System.out.println("8. Cancel a booking");
        System.out.println("9. Passenger manifest");
        System.out.println("0. Exit (saves automatically)");
        System.out.println("(type 'cancel' at any prompt to go back)");
        System.out.print("> ");
    }

    // ---- lookups -------------------------------------------------------

    private static Flight findFlight(String flightId) {
        for (Flight f : manager.getFlights()) {
            if (f.getFlightId().equalsIgnoreCase(flightId)) {
                return f;
            }
        }
        return null;
    }

    private static Booking findBooking(String bookingId) {
        for (Booking b : manager.getBookings()) {
            if (b.getBookingId().equalsIgnoreCase(bookingId)) {
                return b;
            }
        }
        return null;
    }

    private static Flight askFlight() {
        return in.ask("Flight id", s -> {
            Flight f = findFlight(s);
            if (f == null) {
                StringBuilder ids = new StringBuilder();
                for (Flight x : manager.getFlights()) {
                    ids.append(ids.length() == 0 ? "" : ", ").append(x.getFlightId());
                }
                throw new IllegalArgumentException("no flight '" + s + "'. Available: " + ids);
            }
            return f;
        });
    }

    private static Booking askBooking() {
        return in.ask("Booking id", s -> {
            Booking b = findBooking(s);
            if (b == null) {
                throw new IllegalArgumentException("no booking '" + s + "'");
            }
            return b;
        });
    }

    private static String askSeat(Flight flight) {
        Seat[][] map = flight.getSeatMap();
        return in.ask("Seat (e.g. 1A)", s -> {
            String code = s.toUpperCase();
            if (!code.matches("[0-9]{1,3}[A-Z]")) {
                throw new IllegalArgumentException("'" + s + "' is not a seat code, use a row number "
                        + "and a letter like 1A");
            }
            for (Seat[] row : map) {
                for (Seat seat : row) {
                    if (seat.getSeatCode().equals(code)) {
                        if (seat.isOccupied()) {
                            throw new IllegalArgumentException("seat " + code + " is already taken");
                        }
                        return code;
                    }
                }
            }
            throw new IllegalArgumentException("seat " + code + " does not exist on "
                    + flight.getFlightId() + " (rows 1-" + map.length + ", seats A-"
                    + (char) ('A' + map[0].length - 1) + ")");
        });
    }

    // ---- actions -------------------------------------------------------

    private static void showDepartureBoard() {
        OperationalReport report = manager.generateReport(manager.getBaggage());
        System.out.print(report.formatDepartureBoard(manager.getSortedFlights()));
    }

    private static void bookPassenger() {
        Flight flight = askFlight();
        if (flight.getSeatMap().length == 0) {
            System.out.println("Error in Flight id: " + flight.getFlightId()
                    + " has no passenger seats (cargo aircraft).");
            return;
        }
        String name = in.name("Full name");
        String passport = in.passport("Passport number");
        String email = in.email("Email");
        String phone = in.phone("Phone");
        String seat = askSeat(flight);

        String bookingId = "B" + nextBookingNumber;
        Passenger passenger = new Passenger("P" + nextBookingNumber, name, passport, email, phone);
        int before = manager.getBookings().size();
        manager.createBooking(new Booking(bookingId, passenger, flight, seat));
        if (manager.getBookings().size() == before) {
            System.out.println("Error in Seat: " + seat + " could not be assigned, booking not made.");
            return;
        }
        nextBookingNumber++;
        System.out.println("Booked " + bookingId + " for " + name + ", seat " + seat);
    }

    private static void checkIn() {
        Booking booking = askBooking();
        if (!booking.isActive()) {
            System.out.println("Error in Booking id: " + booking.getBookingId() + " was cancelled.");
            return;
        }
        if (booking.isCheckedIn()) {
            System.out.println("Error in Booking id: " + booking.getBookingId() + " is already checked in.");
            return;
        }
        FlightStatus status = booking.getFlight().getStatus();
        if (status == FlightStatus.DEPARTED || status == FlightStatus.CANCELLED) {
            System.out.println("Error in Booking id: flight " + booking.getFlight().getFlightId()
                    + " is " + status + ", check-in is closed.");
            return;
        }
        double weight = in.decimal("Baggage weight (kg)", 0, 100);
        counter.openCounter(booking.getFlight().getAirline().getAirlineCode());
        BoardingPass pass = counter.processPassengerCheckIn(booking, weight);
        if (pass == null) {
            System.out.println("Error in check-in: the counter refused " + booking.getBookingId() + ".");
            return;
        }
        Baggage bag = new Baggage("BG" + booking.getBookingId(), booking.getBookingId(), weight, 23, 10);
        manager.getBaggage().add(bag);
        System.out.println(pass.generateFormattedPass());
        if (bag.calculateExcessFee() > 0) {
            System.out.printf("Excess baggage fee: %.2f%n", bag.calculateExcessFee());
        }
    }

    private static void addFlight() {
        if (manager.getAirlines().isEmpty() || manager.getAirlines().get(0).getFleet().isEmpty()) {
            System.out.println("Error in Add a flight: there is no airline with an aircraft.");
            return;
        }
        Airline airline = manager.getAirlines().get(0);
        Aircraft aircraft = airline.getFleet().get(0);

        int type = in.integer("Type (1=domestic, 2=international, 3=charter)", 1, 3);
        String id = in.ask("Flight id", s -> {
            if (s.isEmpty() || !s.matches("[A-Za-z0-9-]+")) {
                throw new IllegalArgumentException("use letters, digits or - only, e.g. LB300");
            }
            if (findFlight(s) != null) {
                throw new IllegalArgumentException("'" + s + "' is already used");
            }
            return s.toUpperCase();
        });
        String destination = in.name("Destination");
        int departure = in.integer("Departure minute", airport.getCurrentOperatingMinute(), 100000);
        double fare = in.decimal("Base fare", 0, 1_000_000);

        Flight flight;
        switch (type) {
            case 1 -> {
                double tax = in.decimal("Domestic tax rate (0 to 1, e.g. 0.10)", 0, 1);
                flight = new DomesticFlight(id, airline, destination, aircraft, departure, fare, "LB", tax);
            }
            case 2 -> {
                double fee = in.decimal("International service fee", 0, 1_000_000);
                String country = in.name("Destination country");
                flight = new InternationalFlight(id, airline, destination, aircraft, departure, fare,
                        fee, true, country);
            }
            default -> {
                String client = in.name("Client name");
                double fee = in.decimal("Flat group fee", 0, 10_000_000);
                String notes = in.text("Handling notes");
                flight = new CharterFlight(id, airline, destination, aircraft, departure, fare,
                        client, fee, notes);
            }
        }
        manager.scheduleFlight(flight);
        String gate = flight.getGate() == null ? "no free gate" : "gate " + flight.getGate().getGateId();
        System.out.println("Added " + id + " (" + gate + ")");
    }

    private static void cancelBooking() {
        Booking booking = askBooking();
        if (!manager.cancelBooking(booking.getBookingId())) {
            System.out.println("Error in Booking id: " + booking.getBookingId() + " is already cancelled.");
            return;
        }
        System.out.println("Booking cancelled and seat released.");
    }

    private static void showManifest() {
        Flight flight = askFlight();
        ArrayList<Booking> forFlight = new ArrayList<>();
        for (Booking b : manager.getBookings()) {
            if (b.getFlight() == flight) {
                forFlight.add(b);
            }
        }
        System.out.print(manager.generateReport(manager.getBaggage())
                .formatPassengerManifest(flight, forFlight));
    }

    private static void advanceTime() {
        airport.advanceTime(in.integer("Minutes to advance", 1, 100000));
    }
}
