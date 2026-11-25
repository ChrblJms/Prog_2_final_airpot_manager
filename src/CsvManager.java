import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves and loads the seven CSV files in the data folder (Figures 1 and 10).
 * Load order: airlines, aircraft, gates, passengers, flights, bookings, baggage.
 */
public class CsvManager {

    private static final Path DIR = Path.of("data");
    private static final String[] NAMES = {
            "airlines", "aircraft", "gates", "passengers", "flights", "bookings", "baggage"};
    private static final String[] HEADERS = {
            "airlineId,name",
            "aircraftId,airlineId,model,kind,rows,seatsPerRow,cargoCapacityKg",
            "gateId,terminalName,gateLabel",
            "passengerId,fullName,passportNo,email,phone",
            "flightId,flightType,airlineId,aircraftId,destination,departureMinute,gateId,status,basePrice",
            "bookingId,passengerId,flightId,seatLabel,fare,active,checkedIn,checkInMinute",
            "baggageId,bookingId,weightKg,excessFee"};

    private final Input in;

    public CsvManager(Input in) {
        this.in = in;
    }

    // ---- saving --------------------------------------------------------

    /** Writes all files to .tmp copies, then renames them over the old files. */
    public boolean saveAll(AirportManager m) {
        List<List<String>> files = new ArrayList<>();
        for (int i = 0; i < NAMES.length; i++) {
            List<String> lines = new ArrayList<>();
            lines.add(HEADERS[i]);
            files.add(lines);
        }
        for (Airline a : m.getAirlines()) {
            files.get(0).add(a.toCsv());
        }
        for (Aircraft a : m.getAircraft()) {
            files.get(1).add(a.toCsv());
        }
        for (Gate g : m.getGates()) {
            files.get(2).add(g.toCsv());
        }
        for (Passenger p : m.getPassengers()) {
            files.get(3).add(p.toCsv());
        }
        for (Flight f : m.getFlights()) {
            files.get(4).add(f.toCsv());
        }
        for (Booking b : m.getBookings()) {
            files.get(5).add(b.toCsv());
        }
        for (Baggage b : m.getBaggage()) {
            files.get(6).add(b.toCsv());
        }

        // Text fields must not contain quotes or line breaks; commas would also shift the columns.
        for (int i = 0; i < files.size(); i++) {
            List<String> lines = files.get(i);
            int expected = HEADERS[i].split(",").length;
            for (int n = 1; n < lines.size(); n++) {
                String line = lines.get(n);
                if (line.indexOf('"') >= 0 || line.indexOf('\n') >= 0 || line.indexOf('\r') >= 0
                        || line.split(",", -1).length != expected) {
                    System.out.println("Save failed: " + NAMES[i] + ".csv record " + n
                            + " has a comma, quote or line break in a text field: " + line);
                    return false;
                }
            }
        }

        List<Path> temps = new ArrayList<>();
        try {
            Files.createDirectories(DIR);
            for (int i = 0; i < NAMES.length; i++) {
                Path tmp = DIR.resolve(NAMES[i] + ".csv.tmp");
                Files.write(tmp, files.get(i));
                temps.add(tmp);
            }
            for (int i = 0; i < NAMES.length; i++) {
                Path target = DIR.resolve(NAMES[i] + ".csv");
                try {
                    Files.move(temps.get(i), target, StandardCopyOption.REPLACE_EXISTING,
                            StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(temps.get(i), target, StandardCopyOption.REPLACE_EXISTING);
                }
            }
            System.out.println("Saved 7 files to " + DIR + ".");
            return true;
        } catch (IOException | RuntimeException e) {
            for (Path tmp : temps) {
                try {
                    Files.deleteIfExists(tmp);
                } catch (IOException ignored) {
                    // nothing more to do
                }
            }
            System.out.println("Save failed, previous files unchanged: " + e);
            return false;
        }
    }

    // ---- loading -------------------------------------------------------

    /**
     * Loads everything into the (empty) manager. A missing file prints a message and asks whether to
     * start with that file empty; answering no returns false and the program should exit.
     */
    public boolean loadAll(AirportManager m) {
        m.clearAll();
        int skipped = 0;
        for (int i = 0; i < NAMES.length; i++) {
            Path path = DIR.resolve(NAMES[i] + ".csv");
            List<String> lines;
            try {
                if (!Files.exists(path)) {
                    throw new IOException("file not found");
                }
                lines = Files.readAllLines(path);
            } catch (IOException e) {
                System.out.println("Cannot read " + path + ": " + e.getMessage());
                if (in.yesNo("Start with an empty " + NAMES[i] + ".csv?")) {
                    continue;
                }
                return false;
            }
            if (lines.isEmpty() || !lines.get(0).trim().equals(HEADERS[i])) {
                System.out.println(NAMES[i] + ".csv line 1: unexpected header (treated as the header row)");
            }
            for (int n = 1; n < lines.size(); n++) {
                String line = lines.get(n);
                if (line.isBlank()) {
                    continue;
                }
                String[] f = line.split(",", -1);
                try {
                    switch (i) {
                        case 0 -> loadAirline(m, f);
                        case 1 -> loadAircraft(m, f);
                        case 2 -> loadGate(m, f);
                        case 3 -> loadPassenger(m, f);
                        case 4 -> loadFlight(m, f);
                        case 5 -> loadBooking(m, f);
                        default -> loadBaggage(m, f);
                    }
                } catch (IllegalArgumentException e) {
                    System.out.println(NAMES[i] + ".csv line " + (n + 1) + ": " + e.getMessage()
                            + " - row skipped");
                    skipped++;
                }
            }
            if (i == 2) {
                m.rebuildTerminals();
            }
        }
        m.rebuildTerminals();
        m.sortFlights();
        System.out.println("Loaded: " + m.getAirlines().size() + " airlines, " + m.getAircraft().size()
                + " aircraft, " + m.getGates().length + " gates, " + m.getPassengers().size()
                + " passengers, " + m.getFlights().size() + " flights, " + m.getBookings().size()
                + " bookings, " + m.getBaggage().size() + " bags"
                + (skipped > 0 ? " (" + skipped + " rows skipped)" : "") + ".");
        return true;
    }

    // ---- row parsers: each throws IllegalArgumentException with the reason ----

    private static void need(String[] f, int count) {
        if (f.length != count) {
            throw new IllegalArgumentException("expected " + count + " fields but found " + f.length);
        }
    }

    private static String required(String value, String field) {
        if (value.isBlank()) {
            throw new IllegalArgumentException(field + " is empty");
        }
        return value.trim();
    }

    private static int integer(String value, String field, int min, int max) {
        int n;
        try {
            n = Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " '" + value + "' is not a whole number");
        }
        if (n < min || n > max) {
            throw new IllegalArgumentException(field + " " + n + " is outside " + min + " to " + max);
        }
        return n;
    }

    private static double decimal(String value, String field) {
        try {
            double d = Double.parseDouble(value.trim());
            if (Double.isNaN(d) || Double.isInfinite(d) || d < 0) {
                throw new NumberFormatException();
            }
            return d;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " '" + value + "' is not a valid non-negative number");
        }
    }

    private static boolean bool(String value, String field) {
        if (value.equals("TRUE")) {
            return true;
        }
        if (value.equals("FALSE")) {
            return false;
        }
        throw new IllegalArgumentException(field + " must be TRUE or FALSE (found '" + value + "')");
    }

    private void loadAirline(AirportManager m, String[] f) {
        need(f, 2);
        String id = required(f[0], "airlineId");
        String name = required(f[1], "name");
        if (m.findAirline(id) != null) {
            throw new IllegalArgumentException("duplicate airlineId " + id);
        }
        m.getAirlines().add(new Airline(id, name));
    }

    private void loadAircraft(AirportManager m, String[] f) {
        need(f, 7);
        String id = required(f[0], "aircraftId");
        String airlineId = required(f[1], "airlineId");
        String model = required(f[2], "model");
        if (m.findAircraft(id) != null) {
            throw new IllegalArgumentException("duplicate aircraftId " + id);
        }
        Airline airline = m.findAirline(airlineId);
        if (airline == null) {
            throw new IllegalArgumentException("unknown airlineId " + airlineId);
        }
        Aircraft a;
        switch (f[3]) {
            case "PASSENGER" -> a = new PassengerAircraft(id, airlineId, model,
                    integer(f[4], "rows", 1, PassengerAircraft.MAX_ROWS),
                    integer(f[5], "seatsPerRow", 1, PassengerAircraft.MAX_SEATS_PER_ROW));
            case "CARGO" -> a = new CargoAircraft(id, airlineId, model, decimal(f[6], "cargoCapacityKg"));
            default -> throw new IllegalArgumentException("kind must be PASSENGER or CARGO (found '" + f[3] + "')");
        }
        m.getAircraft().add(a);
        airline.addAircraft(a);
    }

    private void loadGate(AirportManager m, String[] f) {
        need(f, 3);
        String id = required(f[0], "gateId");
        if (m.findGate(id) != null) {
            throw new IllegalArgumentException("duplicate gateId " + id);
        }
        m.addGate(new Gate(id, required(f[1], "terminalName"), required(f[2], "gateLabel")));
    }

    private void loadPassenger(AirportManager m, String[] f) {
        need(f, 5);
        String id = required(f[0], "passengerId");
        if (m.findPassenger(id) != null) {
            throw new IllegalArgumentException("duplicate passengerId " + id);
        }
        m.getPassengers().add(new Passenger(id, required(f[1], "fullName"), required(f[2], "passportNo"),
                required(f[3], "email"), required(f[4], "phone")));
    }

    private void loadFlight(AirportManager m, String[] f) {
        need(f, 9);
        String id = required(f[0], "flightId");
        if (m.findFlight(id) != null) {
            throw new IllegalArgumentException("duplicate flightId " + id);
        }
        Airline airline = m.findAirline(f[2]);
        if (airline == null) {
            throw new IllegalArgumentException("unknown airlineId " + f[2]);
        }
        Aircraft plane = m.findAircraft(f[3]);
        if (plane == null) {
            throw new IllegalArgumentException("unknown aircraftId " + f[3]);
        }
        if (!plane.getAirlineId().equals(airline.getAirlineId())) {
            throw new IllegalArgumentException("aircraft " + f[3] + " belongs to another airline");
        }
        String destination = required(f[4], "destination");
        int departure = integer(f[5], "departureMinute", Flight.MIN_DEPARTURE, Flight.MAX_DEPARTURE);
        FlightStatus status;
        try {
            status = FlightStatus.valueOf(f[7]);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("status '" + f[7] + "' is not a valid flight status");
        }
        double price = decimal(f[8], "basePrice");
        Flight flight;
        switch (f[1]) {
            case "DOMESTIC" -> flight = new DomesticFlight(id, airline, plane, destination, departure, price);
            case "INTERNATIONAL" -> flight = new InternationalFlight(id, airline, plane, destination, departure, price);
            case "CHARTER" -> flight = new CharterFlight(id, airline, plane, destination, departure, price);
            default -> throw new IllegalArgumentException("flightType '" + f[1] + "' is not DOMESTIC, INTERNATIONAL or CHARTER");
        }
        flight.setStatus(status);
        if (!f[6].isEmpty()) {
            Gate gate = m.findGate(f[6]);
            if (gate == null) {
                throw new IllegalArgumentException("unknown gateId " + f[6]);
            }
            if (!gate.isFree(departure - Gate.OCCUPANCY_MINUTES, departure)) {
                throw new IllegalArgumentException("gate " + f[6] + " overlaps another flight");
            }
            flight.assignGate(gate);
        }
        m.getFlights().add(flight);
    }

    private void loadBooking(AirportManager m, String[] f) {
        need(f, 8);
        String id = required(f[0], "bookingId");
        if (m.findBooking(id) != null) {
            throw new IllegalArgumentException("duplicate bookingId " + id);
        }
        Passenger passenger = m.findPassenger(f[1]);
        if (passenger == null) {
            throw new IllegalArgumentException("unknown passengerId " + f[1]);
        }
        Flight flight = m.findFlight(f[2]);
        if (flight == null) {
            throw new IllegalArgumentException("unknown flightId " + f[2]);
        }
        Seat seat = flight.findSeat(f[3]);
        if (seat == null) {
            throw new IllegalArgumentException("seat '" + f[3] + "' is not valid on flight " + f[2]);
        }
        double fare = decimal(f[4], "fare");
        boolean active = bool(f[5], "active");
        boolean checkedIn = bool(f[6], "checkedIn");
        int checkInMinute = f[7].isEmpty() ? -1 : integer(f[7], "checkInMinute", 0, 1439);
        if (active) {
            if (Math.abs(fare - flight.calculateFare()) > 0.005) {
                throw new IllegalArgumentException("fare " + f[4] + " does not match the recalculated fare "
                        + CsvConvertible.money(flight.calculateFare()));
            }
            if (!seat.isFree()) {
                throw new IllegalArgumentException("seat " + f[3] + " on " + f[2]
                        + " is already taken by another ACTIVE booking");
            }
            for (Booking b : m.bookingsOfFlight(flight)) {
                if (b.isActive() && b.getPassenger() == passenger) {
                    throw new IllegalArgumentException("passenger " + f[1] + " already has an ACTIVE booking on " + f[2]);
                }
            }
            seat.occupy(passenger.getPassengerId());
        }
        m.getBookings().add(new Booking(id, passenger, flight, seat, fare, active, checkedIn, checkInMinute));
    }

    private void loadBaggage(AirportManager m, String[] f) {
        need(f, 4);
        String id = required(f[0], "baggageId");
        for (Baggage b : m.getBaggage()) {
            if (b.getBaggageId().equals(id)) {
                throw new IllegalArgumentException("duplicate baggageId " + id);
            }
        }
        Booking booking = m.findBooking(f[1]);
        if (booking == null) {
            throw new IllegalArgumentException("unknown bookingId " + f[1]);
        }
        double weight = decimal(f[2], "weightKg");
        Baggage bag = new Baggage(id, booking, weight);   // checks 0 to 32 kg
        double fee = decimal(f[3], "excessFee");
        if (Math.abs(fee - bag.getExcessFee()) > 0.005) {
            throw new IllegalArgumentException("excessFee " + f[3] + " does not match the recalculated fee "
                    + CsvConvertible.money(bag.getExcessFee()));
        }
        booking.getBaggage().add(bag);
        m.getBaggage().add(bag);
    }
}
