import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import java.util.function.Predicate;

/**
 * Holds all data and applies the business rules from the Phase 2 flowcharts.
 * Operations return false (or null) on failure and put the reason in getLastError().
 */
public class AirportManager {

    private final Airport airport;
    private final ArrayList<Flight> flights = new ArrayList<>();
    private final ArrayList<Airline> airlines = new ArrayList<>();
    private final ArrayList<Aircraft> aircraft = new ArrayList<>();
    private final ArrayList<Passenger> passengers = new ArrayList<>();
    private final ArrayList<Booking> bookings = new ArrayList<>();
    private final ArrayList<Baggage> baggage = new ArrayList<>();
    private Gate[] gates = new Gate[0];

    private final Random random = new Random();
    private String lastError = "";

    public AirportManager(Airport airport) {
        this.airport = airport;
    }

    // ---- access --------------------------------------------------------

    public Airport getAirport() {
        return airport;
    }

    public ArrayList<Flight> getFlights() {
        return flights;
    }

    public ArrayList<Airline> getAirlines() {
        return airlines;
    }

    public ArrayList<Aircraft> getAircraft() {
        return aircraft;
    }

    public ArrayList<Passenger> getPassengers() {
        return passengers;
    }

    public ArrayList<Booking> getBookings() {
        return bookings;
    }

    public ArrayList<Baggage> getBaggage() {
        return baggage;
    }

    public Gate[] getGates() {
        return gates;
    }

    public String getLastError() {
        return lastError;
    }

    private boolean fail(String message) {
        lastError = message;
        return false;
    }

    // ---- lookups -------------------------------------------------------

    public Airline findAirline(String id) {
        for (Airline a : airlines) {
            if (a.getAirlineId().equals(id)) {
                return a;
            }
        }
        return null;
    }

    public Aircraft findAircraft(String id) {
        for (Aircraft a : aircraft) {
            if (a.getAircraftId().equals(id)) {
                return a;
            }
        }
        return null;
    }

    public Gate findGate(String id) {
        for (Gate g : gates) {
            if (g.getGateId().equals(id)) {
                return g;
            }
        }
        return null;
    }

    public Passenger findPassenger(String id) {
        for (Passenger p : passengers) {
            if (p.getPassengerId().equals(id)) {
                return p;
            }
        }
        return null;
    }

    public Booking findBooking(String id) {
        for (Booking b : bookings) {
            if (b.getBookingId().equals(id)) {
                return b;
            }
        }
        return null;
    }

    /** Linear search by flight id (exact, case-sensitive). Returns null if absent. */
    public Flight findFlight(String id) {
        for (Flight f : flights) {
            if (f.getFlightId().equals(id)) {
                return f;
            }
        }
        return null;
    }

    /** Linear search by destination (ignore case) with departure at or after earliest. Empty list if none. */
    public ArrayList<Flight> findFlight(String destination, int earliest) {
        ArrayList<Flight> found = new ArrayList<>();
        for (Flight f : flights) {
            if (f.getDestination().equalsIgnoreCase(destination) && f.getDepartureMinute() >= earliest) {
                found.add(f);
            }
        }
        return found;
    }

    public ArrayList<Booking> bookingsOfFlight(Flight flight) {
        ArrayList<Booking> list = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.getFlight() == flight) {
                list.add(b);
            }
        }
        return list;
    }

    public ArrayList<Booking> bookingsOfPassenger(String passengerId) {
        ArrayList<Booking> list = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.getPassenger().getPassengerId().equals(passengerId)) {
                list.add(b);
            }
        }
        return list;
    }

    public ArrayList<CheckInCounter> getCounters() {
        ArrayList<CheckInCounter> list = new ArrayList<>();
        for (Terminal t : airport.getTerminals()) {
            list.addAll(Arrays.asList(t.getCounters()));
        }
        return list;
    }

    // ---- sorting and binary search ------------------------------------

    /** Insertion sort by (departure minute, flight id). */
    public void sortFlights() {
        for (int i = 1; i < flights.size(); i++) {
            Flight key = flights.get(i);
            int j = i - 1;
            while (j >= 0 && flights.get(j).compareTo(key) > 0) {
                flights.set(j + 1, flights.get(j));
                j--;
            }
            flights.set(j + 1, key);
        }
    }

    /** Sorted copy of the flights, used for binary search. */
    public Flight[] sortedSnapshot() {
        sortFlights();
        return flights.toArray(new Flight[0]);
    }

    /** Binary search: index of the first flight departing at or after time, or -1 if none. */
    public int firstIndexFrom(Flight[] sorted, int time) {
        int low = 0;
        int high = sorted.length;
        while (low < high) {
            int mid = (low + high) >>> 1;
            if (sorted[mid].getDepartureMinute() < time) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }
        return low == sorted.length ? -1 : low;
    }

    // ---- ids -----------------------------------------------------------

    private String randomId(String prefix, Predicate<String> taken) {
        String id;
        do {
            id = prefix + (1000 + random.nextInt(9000));
        } while (taken.test(id));
        return id;
    }

    private String nextNumbered(String prefix, Predicate<String> taken) {
        int n = 1;
        while (taken.test(String.format("%s%02d", prefix, n))) {
            n++;
        }
        return String.format("%s%02d", prefix, n);
    }

    // ---- records: airlines, aircraft, passengers -----------------------

    public Airline addAirline(String name) {
        if (!isFilledSafe(name)) {
            lastError = "name must be filled and contain no commas, quotes or line breaks";
            return null;
        }
        Airline airline = new Airline(nextNumbered("AL", id -> findAirline(id) != null), name);
        airlines.add(airline);
        return airline;
    }

    public Aircraft addPassengerAircraft(String airlineId, String model, int rows, int seatsPerRow) {
        Airline airline = findAirline(airlineId);
        if (airline == null) {
            lastError = "unknown airline '" + airlineId + "'";
            return null;
        }
        if (!isFilledSafe(model)) {
            lastError = "model must be filled and contain no commas, quotes or line breaks";
            return null;
        }
        try {
            Aircraft a = new PassengerAircraft(nextNumbered("AC", id -> findAircraft(id) != null),
                    airlineId, model, rows, seatsPerRow);
            aircraft.add(a);
            airline.addAircraft(a);
            return a;
        } catch (IllegalArgumentException e) {
            lastError = e.getMessage();
            return null;
        }
    }

    public Aircraft addCargoAircraft(String airlineId, String model, double capacityKg) {
        Airline airline = findAirline(airlineId);
        if (airline == null) {
            lastError = "unknown airline '" + airlineId + "'";
            return null;
        }
        if (!isFilledSafe(model)) {
            lastError = "model must be filled and contain no commas, quotes or line breaks";
            return null;
        }
        try {
            Aircraft a = new CargoAircraft(nextNumbered("AC", id -> findAircraft(id) != null),
                    airlineId, model, capacityKg);
            aircraft.add(a);
            airline.addAircraft(a);
            return a;
        } catch (IllegalArgumentException e) {
            lastError = e.getMessage();
            return null;
        }
    }

    public boolean deleteAircraft(String id) {
        Aircraft a = findAircraft(id);
        if (a == null) {
            return fail("no aircraft '" + id + "'");
        }
        for (Flight f : flights) {
            if (f.getAircraft() == a) {
                return fail("aircraft " + id + " is used by flight " + f.getFlightId());
            }
        }
        aircraft.remove(a);
        Airline airline = findAirline(a.getAirlineId());
        if (airline != null) {
            airline.getFleet().remove(a);
        }
        return true;
    }

    public Passenger registerPassenger(String fullName, String passport, String email, String phone) {
        if (!isFilledSafe(fullName) || !isFilledSafe(passport) || !isFilledSafe(email) || !isFilledSafe(phone)) {
            lastError = "all fields must be filled and contain no commas, quotes or line breaks";
            return null;
        }
        Passenger p = new Passenger(randomId("P", id -> findPassenger(id) != null),
                fullName, passport, email, phone);
        passengers.add(p);
        return p;
    }

    public boolean deletePassenger(String id) {
        Passenger p = findPassenger(id);
        if (p == null) {
            return fail("no passenger '" + id + "'");
        }
        if (!bookingsOfPassenger(id).isEmpty()) {
            return fail("passenger " + id + " has bookings and cannot be deleted");
        }
        passengers.remove(p);
        return true;
    }

    private static boolean isFilledSafe(String text) {
        return text != null && !text.isBlank() && CsvConvertible.isSafe(text);
    }

    // ---- flights (Figure 3, 4, 12) ------------------------------------

    /** Creates a flight, or returns null with the reason in getLastError(). gateId may be empty. */
    public Flight addFlight(String type, String airlineId, String aircraftId, String destination,
                            int departureMinute, double basePrice, String gateId) {
        if (!isFilledSafe(airlineId) || !isFilledSafe(aircraftId) || !isFilledSafe(destination)
                || !CsvConvertible.isSafe(gateId)) {
            lastError = "text fields must be filled and contain no commas, quotes or line breaks";
            return null;
        }
        Airline airline = findAirline(airlineId);
        Aircraft plane = findAircraft(aircraftId);
        if (airline == null) {
            lastError = "unknown airline '" + airlineId + "'";
            return null;
        }
        if (plane == null || !plane.getAirlineId().equals(airlineId)) {
            lastError = "aircraft '" + aircraftId + "' does not exist or belongs to another airline";
            return null;
        }
        if (departureMinute < Flight.MIN_DEPARTURE || departureMinute > Flight.MAX_DEPARTURE) {
            lastError = "departure minute must be " + Flight.MIN_DEPARTURE + " to " + Flight.MAX_DEPARTURE;
            return null;
        }
        if (Double.isNaN(basePrice) || basePrice < 0) {
            lastError = "base price cannot be negative";
            return null;
        }
        Gate gate = null;
        if (!gateId.isEmpty()) {
            gate = findGate(gateId);
            if (gate == null) {
                lastError = "unknown gate '" + gateId + "'";
                return null;
            }
            if (!gate.isFree(departureMinute - Gate.OCCUPANCY_MINUTES, departureMinute)) {
                lastError = "gate " + gateId + " is busy in the 30 minutes before departure";
                return null;
            }
        }
        String id = randomId("F", x -> findFlight(x) != null);
        Flight flight;
        switch (type.toUpperCase()) {
            case "DOMESTIC" -> flight = new DomesticFlight(id, airline, plane, destination, departureMinute, basePrice);
            case "INTERNATIONAL" -> flight = new InternationalFlight(id, airline, plane, destination, departureMinute, basePrice);
            case "CHARTER" -> flight = new CharterFlight(id, airline, plane, destination, departureMinute, basePrice);
            default -> {
                lastError = "type must be DOMESTIC, INTERNATIONAL or CHARTER";
                return null;
            }
        }
        flights.add(flight);
        flight.assignGate(gate);
        sortFlights();
        return flight;
    }

    public boolean assignGate(String flightId, String gateId) {
        Flight flight = findFlight(flightId);
        if (flight == null) {
            return fail("no flight '" + flightId + "'");
        }
        if (flight.getStatus() != FlightStatus.SCHEDULED) {
            return fail("gate can only change while the flight is SCHEDULED (it is " + flight.getStatus() + ")");
        }
        Gate gate = findGate(gateId);
        if (gate == null) {
            return fail("no gate '" + gateId + "'");
        }
        int end = flight.getDepartureMinute();
        if (!gate.isFree(end - Gate.OCCUPANCY_MINUTES, end, flight)) {
            return fail("gate " + gateId + " overlaps another flight in that interval");
        }
        flight.assignGate(gate);
        return true;
    }

    public boolean changeDeparture(String flightId, int newMinute) {
        Flight flight = findFlight(flightId);
        if (flight == null) {
            return fail("no flight '" + flightId + "'");
        }
        if (flight.getStatus() != FlightStatus.SCHEDULED) {
            return fail("departure can only change while the flight is SCHEDULED");
        }
        if (newMinute < Flight.MIN_DEPARTURE || newMinute > Flight.MAX_DEPARTURE) {
            return fail("departure minute must be " + Flight.MIN_DEPARTURE + " to " + Flight.MAX_DEPARTURE);
        }
        Gate gate = flight.getGate();
        if (gate != null && !gate.isFree(newMinute - Gate.OCCUPANCY_MINUTES, newMinute, flight)) {
            return fail("gate " + gate.getGateId() + " would overlap another flight at the new time");
        }
        flight.setDepartureMinute(newMinute);
        sortFlights();
        return true;
    }

    public boolean changeAircraft(String flightId, String aircraftId) {
        Flight flight = findFlight(flightId);
        if (flight == null) {
            return fail("no flight '" + flightId + "'");
        }
        if (flight.getStatus() != FlightStatus.SCHEDULED) {
            return fail("aircraft can only change while the flight is SCHEDULED");
        }
        Aircraft plane = findAircraft(aircraftId);
        if (plane == null || !plane.getAirlineId().equals(flight.getAirline().getAirlineId())) {
            return fail("aircraft '" + aircraftId + "' does not exist or belongs to another airline");
        }
        String problem = flight.checkAircraftChange(plane);
        if (problem != null) {
            return fail(problem);
        }
        flight.applyAircraft(plane);
        return true;
    }

    /** Figure 12. Cancelling cancels ACTIVE bookings, frees their seats and releases the gate. */
    public boolean changeStatus(String flightId, FlightStatus next) {
        Flight flight = findFlight(flightId);
        if (flight == null) {
            return fail("no flight '" + flightId + "'");
        }
        if (!flight.getStatus().canMoveTo(next)) {
            return fail("cannot change from " + flight.getStatus() + " to " + next);
        }
        if (next == FlightStatus.CANCELLED) {
            for (Booking b : bookingsOfFlight(flight)) {
                b.cancel();
            }
            flight.assignGate(null);
        }
        flight.setStatus(next);
        return true;
    }

    // ---- bookings (Figure 5, 6) ---------------------------------------

    /** Returns the new booking, or null with the reason in getLastError(). */
    public Booking bookSeat(String passengerId, String flightId, String seatLabel) {
        Flight flight = findFlight(flightId);
        if (flight == null) {
            lastError = "no flight '" + flightId + "'";
            return null;
        }
        Passenger passenger = findPassenger(passengerId);
        if (passenger == null) {
            lastError = "no passenger '" + passengerId + "'";
            return null;
        }
        if (flight.getStatus() != FlightStatus.SCHEDULED) {
            lastError = "flight is " + flight.getStatus() + ", not open for booking";
            return null;
        }
        for (Booking b : bookingsOfFlight(flight)) {
            if (b.isActive() && b.getPassenger() == passenger) {
                lastError = "duplicate active booking: " + b.getBookingId();
                return null;
            }
        }
        if (flight.countFreeSeats() == 0) {
            lastError = "flight is full";
            return null;
        }
        Seat seat = flight.findSeat(seatLabel);
        if (seat == null) {
            lastError = "invalid seat '" + seatLabel + "' for this aircraft";
            return null;
        }
        if (!seat.isFree()) {
            lastError = "seat " + seatLabel + " is occupied";
            return null;
        }
        seat.occupy(passengerId);
        Booking booking = new Booking(randomId("B", x -> findBooking(x) != null), passenger, flight,
                seat, flight.calculateFare());
        bookings.add(booking);
        return booking;
    }

    /** requesterId is the passenger asking, or null for staff (no ownership check). */
    public boolean cancelBooking(String bookingId, String requesterId) {
        Booking booking = findBooking(bookingId);
        if (booking == null || (requesterId != null
                && !booking.getPassenger().getPassengerId().equals(requesterId))) {
            return fail("booking not found or not owned by you");
        }
        if (!booking.isActive()) {
            return fail("booking " + bookingId + " is already cancelled");
        }
        if (booking.getFlight().getStatus() == FlightStatus.DEPARTED) {
            return fail("flight has already DEPARTED");
        }
        booking.cancel();
        return true;
    }

    // ---- check-in (Figure 7) ------------------------------------------

    /** Checks everything before bags are weighed. Returns the booking or null with the reason. */
    public Booking checkInPrecheck(String bookingId, CheckInCounter counter) {
        Booking booking = findBooking(bookingId);
        if (booking == null || !booking.isActive()) {
            lastError = "booking not active or not found";
            return null;
        }
        FlightStatus status = booking.getFlight().getStatus();
        if (status != FlightStatus.SCHEDULED && status != FlightStatus.BOARDING) {
            lastError = "flight is " + status + ", not open for check-in";
            return null;
        }
        if (booking.isCheckedIn()) {
            lastError = "already checked in";
            return null;
        }
        if (counter == null || !counter.isOpen()) {
            lastError = "counter closed";
            return null;
        }
        return booking;
    }

    /** Saves the bags, marks the booking checked in and returns the boarding pass. */
    public BoardingPass checkIn(Booking booking, ArrayList<Double> bagWeights, int nowMinute) {
        for (double weight : bagWeights) {
            Baggage bag = new Baggage(randomId("BG", x -> findBaggage(x) != null), booking, weight);
            booking.getBaggage().add(bag);
            baggage.add(bag);
        }
        BoardingPass pass = new BoardingPass(booking, nowMinute,
                booking.getFlight().getDepartureMinute() - Gate.OCCUPANCY_MINUTES);
        booking.markCheckedIn(nowMinute, pass);
        return pass;
    }

    private Baggage findBaggage(String id) {
        for (Baggage b : baggage) {
            if (b.getBaggageId().equals(id)) {
                return b;
            }
        }
        return null;
    }

    // ---- loading support ----------------------------------------------

    /** Removes all data (used before loading). */
    public void clearAll() {
        flights.clear();
        airlines.clear();
        aircraft.clear();
        passengers.clear();
        bookings.clear();
        baggage.clear();
        gates = new Gate[0];
        airport.getTerminals().clear();
    }

    public void addGate(Gate gate) {
        gates = Arrays.copyOf(gates, gates.length + 1);
        gates[gates.length - 1] = gate;
    }

    /** Groups gates into terminals by terminal name and creates two closed counters per terminal. */
    public void rebuildTerminals() {
        airport.getTerminals().clear();
        Map<String, ArrayList<Gate>> byTerminal = new LinkedHashMap<>();
        for (Gate g : gates) {
            byTerminal.computeIfAbsent(g.getTerminalName(), k -> new ArrayList<>()).add(g);
        }
        int counterNumber = 1;
        for (Map.Entry<String, ArrayList<Gate>> entry : byTerminal.entrySet()) {
            CheckInCounter[] counters = {
                    new CheckInCounter("C" + counterNumber++),
                    new CheckInCounter("C" + counterNumber++)
            };
            airport.addTerminal(new Terminal(entry.getKey(),
                    entry.getValue().toArray(new Gate[0]), counters));
        }
        if (airport.getTerminals().isEmpty()) {
            // No gates were loaded, but check-in counters must still exist.
            airport.addTerminal(new Terminal("Main", new Gate[0], new CheckInCounter[] {
                    new CheckInCounter("C1"), new CheckInCounter("C2")}));
        }
    }
}
