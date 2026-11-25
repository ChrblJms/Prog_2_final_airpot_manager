public abstract class Flight implements CsvConvertible, ComparableFlight {

    public static final int MIN_DEPARTURE = 30;
    public static final int MAX_DEPARTURE = 1439;

    protected String flightId;
    protected String destination;
    protected int departureMinute;
    protected double basePrice;
    protected FlightStatus status;
    protected Seat[][] seats;

    private final Airline airline;
    private Aircraft aircraft;
    private Gate gate;

    public Flight(String flightId, Airline airline, Aircraft aircraft, String destination,
                  int departureMinute, double basePrice) {
        this.flightId = flightId;
        this.airline = airline;
        this.aircraft = aircraft;
        this.destination = destination;
        this.departureMinute = departureMinute;
        this.basePrice = basePrice;
        this.status = FlightStatus.SCHEDULED;
        this.gate = null;
        this.seats = buildSeats(aircraft);
    }

    private static Seat[][] buildSeats(Aircraft aircraft) {
        if (aircraft instanceof PassengerAircraft pa) {
            Seat[][] map = new Seat[pa.getRows()][pa.getSeatsPerRow()];
            for (int r = 0; r < pa.getRows(); r++) {
                for (int c = 0; c < pa.getSeatsPerRow(); c++) {
                    map[r][c] = new Seat(r + 1, c);
                }
            }
            return map;
        }
        return new Seat[0][0];
    }

    public abstract double calculateFare();

    public abstract String getFlightType();

    public String getFlightId() {
        return flightId;
    }

    public String getDestination() {
        return destination;
    }

    public int getDepartureMinute() {
        return departureMinute;
    }

    public void setDepartureMinute(int departureMinute) {
        this.departureMinute = departureMinute;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public FlightStatus getStatus() {
        return status;
    }

    public void setStatus(FlightStatus status) {
        this.status = status;
    }

    public Airline getAirline() {
        return airline;
    }

    public Aircraft getAircraft() {
        return aircraft;
    }

    public Gate getGate() {
        return gate;
    }

    /** Moves the flight to a gate (or to no gate with null) and keeps both sides in step. */
    public void assignGate(Gate newGate) {
        if (gate != null) {
            gate.detach(this);
        }
        gate = newGate;
        if (newGate != null) {
            newGate.attach(this);
        }
    }

    public Seat[][] getSeats() {
        return seats;
    }

    /** Finds a seat by label such as 3B, or null if the label is invalid for this flight's seat map. */
    public Seat findSeat(String label) {
        if (label == null || !label.matches("[1-9][0-9]*[A-Z]")) {
            return null;
        }
        int row = Integer.parseInt(label.substring(0, label.length() - 1));
        int col = label.charAt(label.length() - 1) - 'A';
        if (row > seats.length || seats.length == 0 || col >= seats[0].length) {
            return null;
        }
        return seats[row - 1][col];
    }

    public int countFreeSeats() {
        int free = 0;
        for (Seat[] row : seats) {
            for (Seat s : row) {
                if (s.isFree()) {
                    free++;
                }
            }
        }
        return free;
    }

    public int getSeatCount() {
        return seats.length == 0 ? 0 : seats.length * seats[0].length;
    }

    /** Returns null if the aircraft can replace the current one, otherwise the reason it cannot. */
    public String checkAircraftChange(Aircraft newAircraft) {
        Seat[][] newMap = buildSeats(newAircraft);
        for (Seat[] row : seats) {
            for (Seat s : row) {
                if (!s.isFree()) {
                    boolean fits = s.getRow() <= newMap.length && newMap.length > 0
                            && s.getColumn() < newMap[0].length;
                    if (!fits) {
                        return "seat " + s.getLabel() + " is booked and would be removed";
                    }
                }
            }
        }
        return null;
    }

    /** Switches aircraft, keeping occupants. Call checkAircraftChange first. */
    public void applyAircraft(Aircraft newAircraft) {
        Seat[][] newMap = buildSeats(newAircraft);
        for (Seat[] row : seats) {
            for (Seat s : row) {
                if (!s.isFree()) {
                    newMap[s.getRow() - 1][s.getColumn()].occupy(s.getOccupantId());
                }
            }
        }
        this.aircraft = newAircraft;
        this.seats = newMap;
    }

    /** Earlier departure first; equal departures are ordered by flight id. */
    @Override
    public int compareTo(Flight other) {
        int byTime = Integer.compare(departureMinute, other.departureMinute);
        return byTime != 0 ? byTime : flightId.compareTo(other.flightId);
    }

    /** Columns: flightId, flightType, airlineId, aircraftId, destination, departureMinute, gateId, status, basePrice. */
    @Override
    public String toCsv() {
        return flightId + "," + getFlightType() + "," + airline.getAirlineId() + ","
                + aircraft.getAircraftId() + "," + destination + "," + departureMinute + ","
                + (gate == null ? "" : gate.getGateId()) + "," + status + ","
                + CsvConvertible.money(basePrice);
    }
}
