public abstract class Flight implements CsvConvertible, ComparableFlight {

    public static final int MIN_DEPARTURE = 30;
    public static final int MAX_DEPARTURE = 1439;

    private String flightId;
    private String destination;
    private int departureMinute;
    private double basePrice;
    private String status;
    private Seat[][] seats;
    private Airline airline;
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

    // Creates the seat map of an aircraft (cargo aircraft have 0 rows, so no seats)
    private Seat[][] buildSeats(Aircraft aircraft) {
        Seat[][] map = new Seat[aircraft.getRows()][aircraft.getSeatsPerRow()];
        for (int r = 0; r < aircraft.getRows(); r++) {
            for (int c = 0; c < aircraft.getSeatsPerRow(); c++) {
                map[r][c] = new Seat(r + 1, c);
            }
        }
        return map;
    }

    public abstract double calculateFare();

    public abstract String getFlightType();

    public String getFlightId() {
        return this.flightId;
    }

    public String getDestination() {
        return this.destination;
    }

    public int getDepartureMinute() {
        return this.departureMinute;
    }

    public void setDepartureMinute(int departureMinute) {
        this.departureMinute = departureMinute;
    }

    public double getBasePrice() {
        return this.basePrice;
    }

    public String getStatus() {
        return this.status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Airline getAirline() {
        return this.airline;
    }

    public Aircraft getAircraft() {
        return this.aircraft;
    }

    public Gate getGate() {
        return this.gate;
    }

    // Moves the flight to a gate (or to no gate with null) and keeps both sides in step
    public void assignGate(Gate newGate) {
        if (this.gate != null)
            this.gate.detach(this);
        this.gate = newGate;
        if (newGate != null)
            newGate.attach(this);
    }

    public Seat[][] getSeats() {
        return this.seats;
    }

    // Finds a seat by label such as 3B, or null if the label is not valid for this flight
    public Seat findSeat(String label) {
        if (label == null || label.length() < 2 || this.seats.length == 0)
            return null;
        String rowText = label.substring(0, label.length() - 1);
        char letter = label.charAt(label.length() - 1);
        if (letter < 'A' || letter > 'Z' || rowText.charAt(0) == '0' || !Helper.isInteger(rowText))
            return null;
        int row = Integer.parseInt(rowText);
        int col = letter - 'A';
        if (row < 1 || row > this.seats.length || col >= this.seats[0].length)
            return null;
        return this.seats[row - 1][col];
    }

    public int countFreeSeats() {
        int free = 0;
        for (int r = 0; r < this.seats.length; r++) {
            for (int c = 0; c < this.seats[r].length; c++) {
                if (this.seats[r][c].isFree())
                    free++;
            }
        }
        return free;
    }

    public int getSeatCount() {
        if (this.seats.length == 0)
            return 0;
        return this.seats.length * this.seats[0].length;
    }

    // Returns null if the aircraft can replace the current one, otherwise the reason it cannot
    public String checkAircraftChange(Aircraft newAircraft) {
        for (int r = 0; r < this.seats.length; r++) {
            for (int c = 0; c < this.seats[r].length; c++) {
                Seat s = this.seats[r][c];
                if (!s.isFree()) {
                    if (s.getRow() > newAircraft.getRows() || s.getColumn() >= newAircraft.getSeatsPerRow())
                        return "seat " + s.getLabel() + " is booked and would be removed";
                }
            }
        }
        return null;
    }

    // Switches aircraft, keeping the passengers. Call checkAircraftChange first
    public void applyAircraft(Aircraft newAircraft) {
        Seat[][] newMap = buildSeats(newAircraft);
        for (int r = 0; r < this.seats.length; r++) {
            for (int c = 0; c < this.seats[r].length; c++) {
                Seat s = this.seats[r][c];
                if (!s.isFree())
                    newMap[s.getRow() - 1][s.getColumn()].occupy(s.getOccupantId());
            }
        }
        this.aircraft = newAircraft;
        this.seats = newMap;
    }

    // Earlier departure first; equal departures are ordered by flight id
    @Override
    public int compareTo(Flight other) {
        if (this.departureMinute < other.departureMinute)
            return -1;
        if (this.departureMinute > other.departureMinute)
            return 1;
        return this.flightId.compareTo(other.flightId);
    }

    // Columns: flightId, flightType, airlineId, aircraftId, destination, departureMinute, gateId, status, basePrice
    @Override
    public String toCsv() {
        String gateId = "";
        if (this.gate != null)
            gateId = this.gate.getGateId();
        return this.flightId + "," + getFlightType() + "," + this.airline.getAirlineId() + ","
                + this.aircraft.getAircraftId() + "," + this.destination + ","
                + this.departureMinute + "," + gateId + "," + this.status + ","
                + Helper.money(this.basePrice);
    }
}
