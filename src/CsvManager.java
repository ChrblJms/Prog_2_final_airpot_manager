import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves and loads the whole airport to data/airport.csv.
 * One record per line, starting with its type (AIRPORT, TERMINAL, COUNTER, GATE,
 * AIRLINE, AIRCRAFT, FLIGHT, ASSIGN, PASSENGER, BOOKING, BAGGAGE).
 * Commas inside text fields are not supported.
 */
public class CsvManager {

    private static final Path FILE = Path.of("data", "airport.csv");

    private Airport airport;
    private AirportManager manager;

    public CsvManager(Airport airport, AirportManager manager) {
        this.airport = airport;
        this.manager = manager;
    }

    public boolean hasSavedData() {
        return Files.exists(FILE);
    }

    public void saveAll() {
        List<String> lines = new ArrayList<>();
        lines.add("AIRPORT," + airport.toCsv());

        for (Terminal t : airport.getTerminals()) {
            lines.add("TERMINAL," + t.toCsv());
            for (CheckInCounter c : t.getCounters()) {
                lines.add("COUNTER," + c.toCsv());
            }
            for (Gate g : t.getGates()) {
                lines.add("GATE," + g.toCsv());
            }
        }
        for (Airline a : manager.getAirlines()) {
            lines.add("AIRLINE," + a.toCsv());
            for (Aircraft craft : a.getFleet()) {
                lines.add("AIRCRAFT," + a.getAirlineCode() + "," + craft.toCsv());
            }
        }
        for (Flight f : manager.getFlights()) {
            lines.add("FLIGHT," + f.toCsv());
            if (f.getGate() != null) {
                lines.add("ASSIGN," + f.getFlightId() + "," + f.getGate().getGateId());
            }
        }
        for (Booking b : manager.getBookings()) {
            lines.add("PASSENGER," + b.getPassenger().toCsv());
            lines.add("BOOKING," + b.toCsv());
        }
        for (Baggage bag : manager.getBaggage()) {
            lines.add("BAGGAGE," + bag.toCsv());
        }

        try {
            Files.createDirectories(FILE.getParent());
            Files.write(FILE, lines);
            System.out.println("Saved " + lines.size() + " lines to " + FILE);
        } catch (IOException e) {
            System.out.println("Could not save: " + e.getMessage());
        }
    }

    /** Rebuilds everything from the file. Returns false if nothing could be loaded. */
    public boolean loadAll() {
        if (!hasSavedData()) {
            return false;
        }
        try {
            List<String> lines = Files.readAllLines(FILE);
            airport.getTerminals().clear();
            manager.getAirlines().clear();
            manager.getFlights().clear();
            manager.getBookings().clear();
            manager.getBaggage().clear();

            Terminal currentTerminal = null;
            for (String line : lines) {
                if (line.isBlank()) {
                    continue;
                }
                String[] p = line.split(",", -1);
                switch (p[0]) {
                    case "AIRPORT" -> airport.setCurrentOperatingMinute(Integer.parseInt(p[3]));
                    case "TERMINAL" -> {
                        currentTerminal = new Terminal(p[1], p[2]);
                        airport.addTerminal(currentTerminal);
                    }
                    case "COUNTER" -> {
                        CheckInCounter c = new CheckInCounter(p[1], p[2]);
                        if (Boolean.parseBoolean(p[4])) {
                            c.openCounter(p[3]);
                        }
                        airport.findTerminalById(p[2]).addCounter(c);
                    }
                    case "GATE" -> airport.findTerminalById(p[2]).addGate(new Gate(p[1], p[2]));
                    case "AIRLINE" -> manager.addAirline(new Airline(p[1], p[2]));
                    case "AIRCRAFT" -> findAirline(p[1]).addAircraft(readAircraft(p));
                    case "FLIGHT" -> manager.getFlights().add(readFlight(p));
                    case "ASSIGN" -> findGate(p[2]).assignFlight(findFlight(p[1]));
                    case "PASSENGER" -> { /* rebuilt together with its booking below */ }
                    case "BOOKING" -> readBooking(p, lines);
                    case "BAGGAGE" -> manager.getBaggage().add(new Baggage(p[1], p[2],
                            Double.parseDouble(p[3]), Double.parseDouble(p[4]),
                            Double.parseDouble(p[5])));
                    default -> System.out.println("Skipping unknown line: " + line);
                }
            }
            System.out.println("Loaded data from " + FILE);
            return true;
        } catch (IOException | RuntimeException e) {
            System.out.println("Could not load: " + e);
            return false;
        }
    }

    private Aircraft readAircraft(String[] p) {
        // p: AIRCRAFT, airlineCode, KIND, id, model, ...
        if (p[2].equals("PASSENGER")) {
            return new PassengerAircraft(p[3], p[4], Integer.parseInt(p[5]),
                    Integer.parseInt(p[6]), Boolean.parseBoolean(p[7]));
        }
        CargoAircraft cargo = new CargoAircraft(p[3], p[4], Double.parseDouble(p[5]),
                Integer.parseInt(p[7]));
        cargo.addCargoLoad(Double.parseDouble(p[6]));
        return cargo;
    }

    private Flight readFlight(String[] p) {
        // p: FLIGHT, TYPE, id, airlineCode, destination, aircraftId, departure, baseFare, status, extras...
        Airline airline = findAirline(p[3]);
        Aircraft aircraft = airline.findAircraftById(p[5]);
        int departure = Integer.parseInt(p[6]);
        double baseFare = Double.parseDouble(p[7]);
        Flight flight = switch (p[1]) {
            case "DOMESTIC" -> new DomesticFlight(p[2], airline, p[4], aircraft, departure,
                    baseFare, p[9], Double.parseDouble(p[10]));
            case "INTERNATIONAL" -> new InternationalFlight(p[2], airline, p[4], aircraft,
                    departure, baseFare, Double.parseDouble(p[9]), Boolean.parseBoolean(p[10]),
                    p[11]);
            case "CHARTER" -> new CharterFlight(p[2], airline, p[4], aircraft, departure,
                    baseFare, p[9], Double.parseDouble(p[10]), p[11]);
            default -> throw new IllegalArgumentException("Unknown flight type " + p[1]);
        };
        flight.setStatus(FlightStatus.valueOf(p[8]));
        return flight;
    }

    private void readBooking(String[] p, List<String> lines) {
        // p: BOOKING, id, passengerId, flightId, seat, fare, active, checkedIn
        Passenger passenger = null;
        for (String line : lines) {
            String[] q = line.split(",", -1);
            if (q[0].equals("PASSENGER") && q[1].equals(p[2])) {
                passenger = new Passenger(q[1], q[2], q[3], q[4], q[5]);
                break;
            }
        }
        if (passenger == null) {
            throw new IllegalArgumentException("Missing passenger " + p[2]);
        }
        Booking booking = new Booking(p[1], passenger, findFlight(p[3]), p[4]);
        manager.createBooking(booking);
        if (!Boolean.parseBoolean(p[6])) {
            manager.cancelBooking(booking.getBookingId());
        }
        if (Boolean.parseBoolean(p[7])) {
            booking.markCheckedIn();
        }
    }

    private Airline findAirline(String code) {
        for (Airline a : manager.getAirlines()) {
            if (a.getAirlineCode().equals(code)) {
                return a;
            }
        }
        throw new IllegalArgumentException("Unknown airline " + code);
    }

    private Flight findFlight(String id) {
        for (Flight f : manager.getFlights()) {
            if (f.getFlightId().equals(id)) {
                return f;
            }
        }
        throw new IllegalArgumentException("Unknown flight " + id);
    }

    private Gate findGate(String id) {
        for (Gate g : airport.getAllGates()) {
            if (g.getGateId().equals(id)) {
                return g;
            }
        }
        throw new IllegalArgumentException("Unknown gate " + id);
    }
}
