import java.util.ArrayList;
import java.util.Scanner;

/**
 * Entry point of the Airport Management System.
 * Starts AirportManager and CsvManager and runs a console menu.
 */
public class AirportApp {

    private static Airport airport;
    private static AirportManager manager;
    private static CsvManager csv;
    private static CheckInCounter counter;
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

        Scanner in = new Scanner(System.in);
        boolean running = true;
        while (running) {
            printMenu();
            String choice = in.nextLine().trim();
            switch (choice) {
                case "1" -> showDepartureBoard();
                case "2" -> bookPassenger(in);
                case "3" -> checkIn(in);
                case "4" -> advanceTime(in);
                case "5" -> manager.generateReport(manager.getBaggage()).printFinancialSummary();
                case "6" -> csv.saveAll();
                case "7" -> addFlight(in);
                case "8" -> cancelBooking(in);
                case "9" -> showManifest(in);
                case "0" -> running = false;
                default -> System.out.println("Unknown option.");
            }
        }
        csv.saveAll();
        System.out.println("Goodbye.");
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
        System.out.print("> ");
    }

    private static void showDepartureBoard() {
        OperationalReport report = manager.generateReport(manager.getBaggage());
        System.out.print(report.formatDepartureBoard(manager.getSortedFlights()));
    }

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

    private static void bookPassenger(Scanner in) {
        System.out.print("Flight id: ");
        Flight flight = findFlight(in.nextLine().trim());
        if (flight == null) {
            System.out.println("No such flight.");
            return;
        }
        System.out.print("Full name: ");
        String name = in.nextLine().trim();
        System.out.print("Passport number: ");
        String passport = in.nextLine().trim();
        System.out.print("Email: ");
        String email = in.nextLine().trim();
        System.out.print("Phone: ");
        String phone = in.nextLine().trim();
        System.out.print("Seat (e.g. 1A): ");
        String seat = in.nextLine().trim().toUpperCase();

        String bookingId = "B" + nextBookingNumber;
        Passenger passenger = new Passenger("P" + nextBookingNumber, name, passport, email, phone);
        if (!passenger.validateDetails()) {
            System.out.println("Invalid passenger details.");
            return;
        }
        int before = manager.getBookings().size();
        manager.createBooking(new Booking(bookingId, passenger, flight, seat));
        if (manager.getBookings().size() == before) {
            System.out.println("Seat " + seat + " is invalid or already taken.");
            return;
        }
        nextBookingNumber++;
        System.out.println("Booked " + bookingId + " for " + name + ", seat " + seat);
    }

    private static void checkIn(Scanner in) {
        System.out.print("Booking id: ");
        Booking booking = findBooking(in.nextLine().trim());
        if (booking == null) {
            System.out.println("No such booking.");
            return;
        }
        System.out.print("Baggage weight (kg): ");
        double weight;
        try {
            weight = Double.parseDouble(in.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Not a number.");
            return;
        }
        counter.openCounter(booking.getFlight().getAirline().getAirlineCode());
        BoardingPass pass = counter.processPassengerCheckIn(booking, weight);
        if (pass == null) {
            System.out.println("Check-in failed (cancelled or already checked in).");
            return;
        }
        Baggage bag = new Baggage("BG" + booking.getBookingId(), booking.getBookingId(), weight, 23, 10);
        manager.getBaggage().add(bag);
        System.out.println(pass.generateFormattedPass());
        if (bag.calculateExcessFee() > 0) {
            System.out.printf("Excess baggage fee: %.2f%n", bag.calculateExcessFee());
        }
    }

    private static void addFlight(Scanner in) {
        Airline airline = manager.getAirlines().get(0);
        if (airline.getFleet().isEmpty()) {
            System.out.println("The airline has no aircraft.");
            return;
        }
        Aircraft aircraft = airline.getFleet().get(0);
        try {
            System.out.print("Type (1=domestic, 2=international, 3=charter): ");
            String type = in.nextLine().trim();
            System.out.print("Flight id: ");
            String id = in.nextLine().trim();
            if (findFlight(id) != null || id.isEmpty()) {
                System.out.println("Flight id is empty or already used.");
                return;
            }
            System.out.print("Destination: ");
            String destination = in.nextLine().trim();
            System.out.print("Departure minute: ");
            int departure = Integer.parseInt(in.nextLine().trim());
            System.out.print("Base fare: ");
            double fare = Double.parseDouble(in.nextLine().trim());

            Flight flight;
            switch (type) {
                case "1" -> {
                    System.out.print("Domestic tax rate (e.g. 0.10): ");
                    double tax = Double.parseDouble(in.nextLine().trim());
                    flight = new DomesticFlight(id, airline, destination, aircraft, departure, fare, "LB", tax);
                }
                case "2" -> {
                    System.out.print("International service fee: ");
                    double fee = Double.parseDouble(in.nextLine().trim());
                    System.out.print("Destination country: ");
                    String country = in.nextLine().trim();
                    flight = new InternationalFlight(id, airline, destination, aircraft, departure, fare, fee, true, country);
                }
                case "3" -> {
                    System.out.print("Client name: ");
                    String client = in.nextLine().trim();
                    System.out.print("Flat group fee: ");
                    double fee = Double.parseDouble(in.nextLine().trim());
                    System.out.print("Handling notes: ");
                    String notes = in.nextLine().trim();
                    flight = new CharterFlight(id, airline, destination, aircraft, departure, fare, client, fee, notes);
                }
                default -> {
                    System.out.println("Unknown type.");
                    return;
                }
            }
            manager.scheduleFlight(flight);
            String gate = flight.getGate() == null ? "no free gate" : "gate " + flight.getGate().getGateId();
            System.out.println("Added " + id + " (" + gate + ")");
        } catch (NumberFormatException e) {
            System.out.println("Not a number, flight not added.");
        }
    }

    private static void cancelBooking(Scanner in) {
        System.out.print("Booking id: ");
        if (manager.cancelBooking(in.nextLine().trim())) {
            System.out.println("Booking cancelled and seat released.");
        } else {
            System.out.println("No active booking with that id.");
        }
    }

    private static void showManifest(Scanner in) {
        System.out.print("Flight id: ");
        Flight flight = findFlight(in.nextLine().trim());
        if (flight == null) {
            System.out.println("No such flight.");
            return;
        }
        ArrayList<Booking> forFlight = new ArrayList<>();
        for (Booking b : manager.getBookings()) {
            if (b.getFlight() == flight) {
                forFlight.add(b);
            }
        }
        System.out.print(manager.generateReport(manager.getBaggage())
                .formatPassengerManifest(flight, forFlight));
    }

    private static void advanceTime(Scanner in) {
        System.out.print("Minutes to advance: ");
        try {
            airport.advanceTime(Integer.parseInt(in.nextLine().trim()));
        } catch (NumberFormatException e) {
            System.out.println("Not a number.");
        }
    }
}
