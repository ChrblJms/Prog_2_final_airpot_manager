import java.util.Random;

// Holds all the data and applies the business rules from the Phase 2 flowcharts.
// Operations return false (or null) on failure and put the reason in getLastError().
public class AirportManager {

    public static final int MAX_AIRLINES = 50;
    public static final int MAX_AIRCRAFT = 100;
    public static final int MAX_GATES = 50;
    public static final int MAX_PASSENGERS = 200;
    public static final int MAX_FLIGHTS = 200;
    public static final int MAX_BOOKINGS = 1000;
    public static final int MAX_BAGGAGE = 2000;

    private Airport airport;
    private Airline[] airlines = new Airline[MAX_AIRLINES];
    private int airlineCount = 0;
    private Aircraft[] aircraft = new Aircraft[MAX_AIRCRAFT];
    private int aircraftCount = 0;
    private Gate[] gates = new Gate[MAX_GATES];
    private int gateCount = 0;
    private Passenger[] passengers = new Passenger[MAX_PASSENGERS];
    private int passengerCount = 0;
    private Flight[] flights = new Flight[MAX_FLIGHTS];
    private int flightCount = 0;
    private Booking[] bookings = new Booking[MAX_BOOKINGS];
    private int bookingCount = 0;
    private Baggage[] baggage = new Baggage[MAX_BAGGAGE];
    private int baggageCount = 0;

    private Random random = new Random();
    private String lastError = "";

    public AirportManager(Airport airport) {
        this.airport = airport;
    }

    // ---- access --------------------------------------------------------

    public Airport getAirport() {
        return this.airport;
    }

    public Airline[] getAirlines() {
        return this.airlines;
    }

    public int getAirlineCount() {
        return this.airlineCount;
    }

    public Aircraft[] getAircraft() {
        return this.aircraft;
    }

    public int getAircraftCount() {
        return this.aircraftCount;
    }

    public Gate[] getGates() {
        return this.gates;
    }

    public int getGateCount() {
        return this.gateCount;
    }

    public Passenger[] getPassengers() {
        return this.passengers;
    }

    public int getPassengerCount() {
        return this.passengerCount;
    }

    public Flight[] getFlights() {
        return this.flights;
    }

    public int getFlightCount() {
        return this.flightCount;
    }

    public Booking[] getBookings() {
        return this.bookings;
    }

    public int getBookingCount() {
        return this.bookingCount;
    }

    public Baggage[] getBaggage() {
        return this.baggage;
    }

    public int getBaggageCount() {
        return this.baggageCount;
    }

    public String getLastError() {
        return this.lastError;
    }

    private boolean fail(String message) {
        this.lastError = message;
        return false;
    }

    // ---- adding records (return false when the list is full) -----------

    public boolean addAirlineRecord(Airline airline) {
        if (this.airlineCount >= MAX_AIRLINES)
            return fail("too many airlines (maximum " + MAX_AIRLINES + ")");
        this.airlines[this.airlineCount] = airline;
        this.airlineCount++;
        return true;
    }

    public boolean addAircraftRecord(Aircraft plane) {
        if (this.aircraftCount >= MAX_AIRCRAFT)
            return fail("too many aircraft (maximum " + MAX_AIRCRAFT + ")");
        this.aircraft[this.aircraftCount] = plane;
        this.aircraftCount++;
        return true;
    }

    public boolean addGate(Gate gate) {
        if (this.gateCount >= MAX_GATES)
            return fail("too many gates (maximum " + MAX_GATES + ")");
        this.gates[this.gateCount] = gate;
        this.gateCount++;
        return true;
    }

    public boolean addPassengerRecord(Passenger passenger) {
        if (this.passengerCount >= MAX_PASSENGERS)
            return fail("too many passengers (maximum " + MAX_PASSENGERS + ")");
        this.passengers[this.passengerCount] = passenger;
        this.passengerCount++;
        return true;
    }

    public boolean addFlightRecord(Flight flight) {
        if (this.flightCount >= MAX_FLIGHTS)
            return fail("too many flights (maximum " + MAX_FLIGHTS + ")");
        this.flights[this.flightCount] = flight;
        this.flightCount++;
        return true;
    }

    public boolean addBookingRecord(Booking booking) {
        if (this.bookingCount >= MAX_BOOKINGS)
            return fail("too many bookings (maximum " + MAX_BOOKINGS + ")");
        this.bookings[this.bookingCount] = booking;
        this.bookingCount++;
        return true;
    }

    public boolean addBaggageRecord(Baggage bag) {
        if (this.baggageCount >= MAX_BAGGAGE)
            return fail("too many bags (maximum " + MAX_BAGGAGE + ")");
        this.baggage[this.baggageCount] = bag;
        this.baggageCount++;
        return true;
    }

    // ---- lookups -------------------------------------------------------

    public Airline findAirline(String id) {
        for (int i = 0; i < this.airlineCount; i++) {
            if (this.airlines[i].getAirlineId().equals(id))
                return this.airlines[i];
        }
        return null;
    }

    public Aircraft findAircraft(String id) {
        for (int i = 0; i < this.aircraftCount; i++) {
            if (this.aircraft[i].getAircraftId().equals(id))
                return this.aircraft[i];
        }
        return null;
    }

    public Gate findGate(String id) {
        for (int i = 0; i < this.gateCount; i++) {
            if (this.gates[i].getGateId().equals(id))
                return this.gates[i];
        }
        return null;
    }

    public Passenger findPassenger(String id) {
        for (int i = 0; i < this.passengerCount; i++) {
            if (this.passengers[i].getPassengerId().equals(id))
                return this.passengers[i];
        }
        return null;
    }

    public Booking findBooking(String id) {
        for (int i = 0; i < this.bookingCount; i++) {
            if (this.bookings[i].getBookingId().equals(id))
                return this.bookings[i];
        }
        return null;
    }

    private Baggage findBaggage(String id) {
        for (int i = 0; i < this.baggageCount; i++) {
            if (this.baggage[i].getBaggageId().equals(id))
                return this.baggage[i];
        }
        return null;
    }

    // Linear search by flight id (exact). Returns null if absent
    public Flight findFlight(String id) {
        for (int i = 0; i < this.flightCount; i++) {
            if (this.flights[i].getFlightId().equals(id))
                return this.flights[i];
        }
        return null;
    }

    // Linear search by destination (ignore case) with departure at or after earliest.
    // Returns an array with the flights found (empty if none)
    public Flight[] findFlight(String destination, int earliest) {
        int count = 0;
        for (int i = 0; i < this.flightCount; i++) {
            if (this.flights[i].getDestination().equalsIgnoreCase(destination)
                    && this.flights[i].getDepartureMinute() >= earliest)
                count++;
        }
        Flight[] found = new Flight[count];
        int n = 0;
        for (int i = 0; i < this.flightCount; i++) {
            if (this.flights[i].getDestination().equalsIgnoreCase(destination)
                    && this.flights[i].getDepartureMinute() >= earliest) {
                found[n] = this.flights[i];
                n++;
            }
        }
        return found;
    }

    // All bookings (active or not) of one flight
    public Booking[] bookingsOfFlight(Flight flight) {
        int count = 0;
        for (int i = 0; i < this.bookingCount; i++) {
            if (this.bookings[i].getFlight() == flight)
                count++;
        }
        Booking[] list = new Booking[count];
        int n = 0;
        for (int i = 0; i < this.bookingCount; i++) {
            if (this.bookings[i].getFlight() == flight) {
                list[n] = this.bookings[i];
                n++;
            }
        }
        return list;
    }

    // All bookings (active or not) of one passenger
    public Booking[] bookingsOfPassenger(String passengerId) {
        int count = 0;
        for (int i = 0; i < this.bookingCount; i++) {
            if (this.bookings[i].getPassenger().getPassengerId().equals(passengerId))
                count++;
        }
        Booking[] list = new Booking[count];
        int n = 0;
        for (int i = 0; i < this.bookingCount; i++) {
            if (this.bookings[i].getPassenger().getPassengerId().equals(passengerId)) {
                list[n] = this.bookings[i];
                n++;
            }
        }
        return list;
    }

    // All check-in counters of all terminals
    public CheckInCounter[] getCounters() {
        int count = 0;
        for (int t = 0; t < this.airport.getTerminalCount(); t++)
            count += this.airport.getTerminals()[t].getCounters().length;
        CheckInCounter[] list = new CheckInCounter[count];
        int n = 0;
        for (int t = 0; t < this.airport.getTerminalCount(); t++) {
            CheckInCounter[] counters = this.airport.getTerminals()[t].getCounters();
            for (int c = 0; c < counters.length; c++) {
                list[n] = counters[c];
                n++;
            }
        }
        return list;
    }

    // ---- sorting and binary search ------------------------------------

    // Insertion sort by (departure minute, flight id)
    public void sortFlights() {
        for (int i = 1; i < this.flightCount; i++) {
            Flight key = this.flights[i];
            int j = i - 1;
            while (j >= 0 && this.flights[j].compareTo(key) > 0) {
                this.flights[j + 1] = this.flights[j];
                j--;
            }
            this.flights[j + 1] = key;
        }
    }

    // Sorted copy of the flights (exact size), used for binary search
    public Flight[] sortedSnapshot() {
        sortFlights();
        Flight[] copy = new Flight[this.flightCount];
        for (int i = 0; i < this.flightCount; i++)
            copy[i] = this.flights[i];
        return copy;
    }

    // Binary search: index of the first flight departing at or after time, or -1 if none
    public int firstIndexFrom(Flight[] sorted, int time) {
        int low = 0;
        int high = sorted.length;
        while (low < high) {
            int mid = (low + high) / 2;
            if (sorted[mid].getDepartureMinute() < time)
                low = mid + 1;
            else
                high = mid;
        }
        if (low == sorted.length)
            return -1;
        return low;
    }

    // ---- ids -----------------------------------------------------------

    private String newAirlineId() {
        int n = 1;
        while (findAirline(numbered("AL", n)) != null)
            n++;
        return numbered("AL", n);
    }

    private String newAircraftId() {
        int n = 1;
        while (findAircraft(numbered("AC", n)) != null)
            n++;
        return numbered("AC", n);
    }

    // AL01, AL02, ... (two digits)
    private String numbered(String prefix, int n) {
        if (n < 10)
            return prefix + "0" + n;
        return prefix + n;
    }

    private String newPassengerId() {
        String id = "P" + (1000 + this.random.nextInt(9000));
        while (findPassenger(id) != null)
            id = "P" + (1000 + this.random.nextInt(9000));
        return id;
    }

    private String newFlightId() {
        String id = "F" + (1000 + this.random.nextInt(9000));
        while (findFlight(id) != null)
            id = "F" + (1000 + this.random.nextInt(9000));
        return id;
    }

    private String newBookingId() {
        String id = "B" + (1000 + this.random.nextInt(9000));
        while (findBooking(id) != null)
            id = "B" + (1000 + this.random.nextInt(9000));
        return id;
    }

    private String newBaggageId() {
        String id = "BG" + (1000 + this.random.nextInt(9000));
        while (findBaggage(id) != null)
            id = "BG" + (1000 + this.random.nextInt(9000));
        return id;
    }

    // ---- records: airlines, aircraft, passengers -----------------------

    public Airline addAirline(String name) {
        if (!isFilledSafe(name)) {
            this.lastError = "name must be filled and contain no commas, quotes or line breaks";
            return null;
        }
        Airline airline = new Airline(newAirlineId(), name);
        if (!addAirlineRecord(airline))
            return null;
        return airline;
    }

    public Aircraft addPassengerAircraft(String airlineId, String model, int rows, int seatsPerRow) {
        Airline airline = findAirline(airlineId);
        if (airline == null) {
            this.lastError = "unknown airline '" + airlineId + "'";
            return null;
        }
        if (!isFilledSafe(model)) {
            this.lastError = "model must be filled and contain no commas, quotes or line breaks";
            return null;
        }
        if (rows < 1 || rows > PassengerAircraft.MAX_ROWS) {
            this.lastError = "rows must be 1 to " + PassengerAircraft.MAX_ROWS + " (got " + rows + ")";
            return null;
        }
        if (seatsPerRow < 1 || seatsPerRow > PassengerAircraft.MAX_SEATS_PER_ROW) {
            this.lastError = "seats per row must be 1 to " + PassengerAircraft.MAX_SEATS_PER_ROW
                    + " (got " + seatsPerRow + ")";
            return null;
        }
        if (airline.getFleetCount() >= Airline.MAX_FLEET) {
            this.lastError = "this airline already has " + Airline.MAX_FLEET + " aircraft";
            return null;
        }
        Aircraft plane = new PassengerAircraft(newAircraftId(), airlineId, model, rows, seatsPerRow);
        if (!addAircraftRecord(plane))
            return null;
        airline.addAircraft(plane);
        return plane;
    }

    public Aircraft addCargoAircraft(String airlineId, String model, double capacityKg) {
        Airline airline = findAirline(airlineId);
        if (airline == null) {
            this.lastError = "unknown airline '" + airlineId + "'";
            return null;
        }
        if (!isFilledSafe(model)) {
            this.lastError = "model must be filled and contain no commas, quotes or line breaks";
            return null;
        }
        if (capacityKg <= 0 || capacityKg > CargoAircraft.MAX_CARGO_KG) {
            this.lastError = "cargo capacity must be above 0 and at most " + (int) CargoAircraft.MAX_CARGO_KG + " kg";
            return null;
        }
        if (airline.getFleetCount() >= Airline.MAX_FLEET) {
            this.lastError = "this airline already has " + Airline.MAX_FLEET + " aircraft";
            return null;
        }
        Aircraft plane = new CargoAircraft(newAircraftId(), airlineId, model, capacityKg);
        if (!addAircraftRecord(plane))
            return null;
        airline.addAircraft(plane);
        return plane;
    }

    public boolean deleteAircraft(String id) {
        Aircraft plane = findAircraft(id);
        if (plane == null)
            return fail("no aircraft '" + id + "'");
        for (int i = 0; i < this.flightCount; i++) {
            if (this.flights[i].getAircraft() == plane)
                return fail("aircraft " + id + " is used by flight " + this.flights[i].getFlightId());
        }
        for (int i = 0; i < this.aircraftCount; i++) {
            if (this.aircraft[i] == plane) {
                for (int j = i; j < this.aircraftCount - 1; j++)
                    this.aircraft[j] = this.aircraft[j + 1];
                this.aircraftCount--;
                this.aircraft[this.aircraftCount] = null;
                break;
            }
        }
        Airline airline = findAirline(plane.getAirlineId());
        if (airline != null)
            airline.removeAircraft(plane);
        return true;
    }

    public Passenger registerPassenger(String fullName, String passport, String email, String phone) {
        if (!isFilledSafe(fullName) || !isFilledSafe(passport) || !isFilledSafe(email) || !isFilledSafe(phone)) {
            this.lastError = "all fields must be filled and contain no commas, quotes or line breaks";
            return null;
        }
        Passenger p = new Passenger(newPassengerId(), fullName, passport, email, phone);
        if (!addPassengerRecord(p))
            return null;
        return p;
    }

    public boolean deletePassenger(String id) {
        Passenger p = findPassenger(id);
        if (p == null)
            return fail("no passenger '" + id + "'");
        if (bookingsOfPassenger(id).length > 0)
            return fail("passenger " + id + " has bookings and cannot be deleted");
        for (int i = 0; i < this.passengerCount; i++) {
            if (this.passengers[i] == p) {
                for (int j = i; j < this.passengerCount - 1; j++)
                    this.passengers[j] = this.passengers[j + 1];
                this.passengerCount--;
                this.passengers[this.passengerCount] = null;
                break;
            }
        }
        return true;
    }

    private boolean isFilledSafe(String text) {
        return text != null && text.trim().length() > 0 && Helper.isSafe(text);
    }

    // ---- flights (Figure 3, 4, 12) ------------------------------------

    // Creates a flight, or returns null with the reason in getLastError(). gateId may be empty
    public Flight addFlight(String type, String airlineId, String aircraftId, String destination,
                            int departureMinute, double basePrice, String gateId) {
        if (!isFilledSafe(airlineId) || !isFilledSafe(aircraftId) || !isFilledSafe(destination)
                || !Helper.isSafe(gateId)) {
            this.lastError = "text fields must be filled and contain no commas, quotes or line breaks";
            return null;
        }
        Airline airline = findAirline(airlineId);
        Aircraft plane = findAircraft(aircraftId);
        if (airline == null) {
            this.lastError = "unknown airline '" + airlineId + "'";
            return null;
        }
        if (plane == null || !plane.getAirlineId().equals(airlineId)) {
            this.lastError = "aircraft '" + aircraftId + "' does not exist or belongs to another airline";
            return null;
        }
        if (departureMinute < Flight.MIN_DEPARTURE || departureMinute > Flight.MAX_DEPARTURE) {
            this.lastError = "departure minute must be " + Flight.MIN_DEPARTURE + " to " + Flight.MAX_DEPARTURE;
            return null;
        }
        if (basePrice < 0) {
            this.lastError = "base price cannot be negative";
            return null;
        }
        Gate gate = null;
        if (gateId.length() > 0) {
            gate = findGate(gateId);
            if (gate == null) {
                this.lastError = "unknown gate '" + gateId + "'";
                return null;
            }
            if (!gate.isFree(departureMinute - Gate.OCCUPANCY_MINUTES, departureMinute)) {
                this.lastError = "gate " + gateId + " is busy in the 30 minutes before departure";
                return null;
            }
        }
        String id = newFlightId();
        Flight flight;
        if (type.equalsIgnoreCase("DOMESTIC"))
            flight = new DomesticFlight(id, airline, plane, destination, departureMinute, basePrice);
        else if (type.equalsIgnoreCase("INTERNATIONAL"))
            flight = new InternationalFlight(id, airline, plane, destination, departureMinute, basePrice);
        else if (type.equalsIgnoreCase("CHARTER"))
            flight = new CharterFlight(id, airline, plane, destination, departureMinute, basePrice);
        else {
            this.lastError = "type must be DOMESTIC, INTERNATIONAL or CHARTER";
            return null;
        }
        if (!addFlightRecord(flight))
            return null;
        flight.assignGate(gate);
        sortFlights();
        return flight;
    }

    public boolean assignGate(String flightId, String gateId) {
        Flight flight = findFlight(flightId);
        if (flight == null)
            return fail("no flight '" + flightId + "'");
        if (!flight.getStatus().equals(FlightStatus.SCHEDULED))
            return fail("gate can only change while the flight is SCHEDULED (it is " + flight.getStatus() + ")");
        Gate gate = findGate(gateId);
        if (gate == null)
            return fail("no gate '" + gateId + "'");
        int end = flight.getDepartureMinute();
        if (!gate.isFree(end - Gate.OCCUPANCY_MINUTES, end, flight))
            return fail("gate " + gateId + " overlaps another flight in that interval");
        flight.assignGate(gate);
        return true;
    }

    public boolean changeDeparture(String flightId, int newMinute) {
        Flight flight = findFlight(flightId);
        if (flight == null)
            return fail("no flight '" + flightId + "'");
        if (!flight.getStatus().equals(FlightStatus.SCHEDULED))
            return fail("departure can only change while the flight is SCHEDULED");
        if (newMinute < Flight.MIN_DEPARTURE || newMinute > Flight.MAX_DEPARTURE)
            return fail("departure minute must be " + Flight.MIN_DEPARTURE + " to " + Flight.MAX_DEPARTURE);
        Gate gate = flight.getGate();
        if (gate != null && !gate.isFree(newMinute - Gate.OCCUPANCY_MINUTES, newMinute, flight))
            return fail("gate " + gate.getGateId() + " would overlap another flight at the new time");
        flight.setDepartureMinute(newMinute);
        sortFlights();
        return true;
    }

    public boolean changeAircraft(String flightId, String aircraftId) {
        Flight flight = findFlight(flightId);
        if (flight == null)
            return fail("no flight '" + flightId + "'");
        if (!flight.getStatus().equals(FlightStatus.SCHEDULED))
            return fail("aircraft can only change while the flight is SCHEDULED");
        Aircraft plane = findAircraft(aircraftId);
        if (plane == null || !plane.getAirlineId().equals(flight.getAirline().getAirlineId()))
            return fail("aircraft '" + aircraftId + "' does not exist or belongs to another airline");
        String problem = flight.checkAircraftChange(plane);
        if (problem != null)
            return fail(problem);
        flight.applyAircraft(plane);
        return true;
    }

    // Figure 12. Cancelling cancels ACTIVE bookings, frees their seats and releases the gate
    public boolean changeStatus(String flightId, String next) {
        Flight flight = findFlight(flightId);
        if (flight == null)
            return fail("no flight '" + flightId + "'");
        if (!FlightStatus.canMove(flight.getStatus(), next))
            return fail("cannot change from " + flight.getStatus() + " to " + next);
        if (next.equals(FlightStatus.CANCELLED)) {
            Booking[] list = bookingsOfFlight(flight);
            for (int i = 0; i < list.length; i++)
                list[i].cancel();
            flight.assignGate(null);
        }
        flight.setStatus(next);
        return true;
    }

    // ---- bookings (Figure 5, 6) ---------------------------------------

    // Returns the new booking, or null with the reason in getLastError()
    public Booking bookSeat(String passengerId, String flightId, String seatLabel) {
        Flight flight = findFlight(flightId);
        if (flight == null) {
            this.lastError = "no flight '" + flightId + "'";
            return null;
        }
        Passenger passenger = findPassenger(passengerId);
        if (passenger == null) {
            this.lastError = "no passenger '" + passengerId + "'";
            return null;
        }
        if (!flight.getStatus().equals(FlightStatus.SCHEDULED)) {
            this.lastError = "flight is " + flight.getStatus() + ", not open for booking";
            return null;
        }
        Booking[] onFlight = bookingsOfFlight(flight);
        for (int i = 0; i < onFlight.length; i++) {
            if (onFlight[i].isActive() && onFlight[i].getPassenger() == passenger) {
                this.lastError = "duplicate active booking: " + onFlight[i].getBookingId();
                return null;
            }
        }
        if (flight.countFreeSeats() == 0) {
            this.lastError = "flight is full";
            return null;
        }
        Seat seat = flight.findSeat(seatLabel);
        if (seat == null) {
            this.lastError = "invalid seat '" + seatLabel + "' for this aircraft";
            return null;
        }
        if (!seat.isFree()) {
            this.lastError = "seat " + seatLabel + " is occupied";
            return null;
        }
        if (this.bookingCount >= MAX_BOOKINGS) {
            this.lastError = "too many bookings (maximum " + MAX_BOOKINGS + ")";
            return null;
        }
        seat.occupy(passengerId);
        Booking booking = new Booking(newBookingId(), passenger, flight, seat, flight.calculateFare());
        addBookingRecord(booking);
        return booking;
    }

    // requesterId is the passenger asking, or null for staff (no ownership check)
    public boolean cancelBooking(String bookingId, String requesterId) {
        Booking booking = findBooking(bookingId);
        if (booking == null || (requesterId != null
                && !booking.getPassenger().getPassengerId().equals(requesterId)))
            return fail("booking not found or not owned by you");
        if (!booking.isActive())
            return fail("booking " + bookingId + " is already cancelled");
        if (booking.getFlight().getStatus().equals(FlightStatus.DEPARTED))
            return fail("flight has already DEPARTED");
        booking.cancel();
        return true;
    }

    // ---- check-in (Figure 7) ------------------------------------------

    // Checks everything before bags are weighed. Returns the booking or null with the reason
    public Booking checkInPrecheck(String bookingId, CheckInCounter counter) {
        Booking booking = findBooking(bookingId);
        if (booking == null || !booking.isActive()) {
            this.lastError = "booking not active or not found";
            return null;
        }
        String status = booking.getFlight().getStatus();
        if (!status.equals(FlightStatus.SCHEDULED) && !status.equals(FlightStatus.BOARDING)) {
            this.lastError = "flight is " + status + ", not open for check-in";
            return null;
        }
        if (booking.isCheckedIn()) {
            this.lastError = "already checked in";
            return null;
        }
        if (counter == null || !counter.isOpen()) {
            this.lastError = "counter closed";
            return null;
        }
        return booking;
    }

    // Saves the bags, marks the booking checked in and returns the boarding pass
    // (null with the reason in getLastError() if there is no room for the bags)
    public BoardingPass checkIn(Booking booking, double[] bagWeights, int bagCount, int nowMinute) {
        if (this.baggageCount + bagCount > MAX_BAGGAGE) {
            this.lastError = "too many bags in the system (maximum " + MAX_BAGGAGE + ")";
            return null;
        }
        for (int i = 0; i < bagCount; i++) {
            Baggage bag = new Baggage(newBaggageId(), booking, bagWeights[i]);
            booking.addBaggage(bag);
            addBaggageRecord(bag);
        }
        BoardingPass pass = new BoardingPass(booking, nowMinute,
                booking.getFlight().getDepartureMinute() - Gate.OCCUPANCY_MINUTES);
        booking.markCheckedIn(nowMinute, pass);
        return pass;
    }

    // ---- loading support ----------------------------------------------

    // Removes all data (used before loading)
    public void clearAll() {
        this.airlines = new Airline[MAX_AIRLINES];
        this.airlineCount = 0;
        this.aircraft = new Aircraft[MAX_AIRCRAFT];
        this.aircraftCount = 0;
        this.gates = new Gate[MAX_GATES];
        this.gateCount = 0;
        this.passengers = new Passenger[MAX_PASSENGERS];
        this.passengerCount = 0;
        this.flights = new Flight[MAX_FLIGHTS];
        this.flightCount = 0;
        this.bookings = new Booking[MAX_BOOKINGS];
        this.bookingCount = 0;
        this.baggage = new Baggage[MAX_BAGGAGE];
        this.baggageCount = 0;
        this.airport.clearTerminals();
    }

    // Groups gates into terminals by terminal name and creates two closed counters per terminal
    public void rebuildTerminals() {
        this.airport.clearTerminals();
        String[] names = new String[MAX_GATES];
        int nameCount = 0;
        for (int i = 0; i < this.gateCount; i++) {
            boolean known = false;
            for (int j = 0; j < nameCount; j++) {
                if (names[j].equals(this.gates[i].getTerminalName()))
                    known = true;
            }
            if (!known) {
                names[nameCount] = this.gates[i].getTerminalName();
                nameCount++;
            }
        }
        int counterNumber = 1;
        for (int t = 0; t < nameCount; t++) {
            int count = 0;
            for (int i = 0; i < this.gateCount; i++) {
                if (this.gates[i].getTerminalName().equals(names[t]))
                    count++;
            }
            Gate[] terminalGates = new Gate[count];
            int n = 0;
            for (int i = 0; i < this.gateCount; i++) {
                if (this.gates[i].getTerminalName().equals(names[t])) {
                    terminalGates[n] = this.gates[i];
                    n++;
                }
            }
            CheckInCounter[] counters = new CheckInCounter[2];
            counters[0] = new CheckInCounter("C" + counterNumber);
            counters[1] = new CheckInCounter("C" + (counterNumber + 1));
            counterNumber += 2;
            this.airport.addTerminal(new Terminal(names[t], terminalGates, counters));
        }
        if (this.airport.getTerminalCount() == 0) {
            // No gates were loaded, but check-in counters must still exist
            CheckInCounter[] counters = new CheckInCounter[2];
            counters[0] = new CheckInCounter("C1");
            counters[1] = new CheckInCounter("C2");
            this.airport.addTerminal(new Terminal("Main", new Gate[0], counters));
        }
    }
}
