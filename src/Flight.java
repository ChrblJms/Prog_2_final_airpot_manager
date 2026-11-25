public abstract class Flight implements CsvConvertible, ComparableFlight {

    private String flightId;
    private double baseFare;
    private int departureTime;
    private FlightStatus status;
    private Airline airline;
    private String destination;
    private Aircraft aircraft;
    private Gate gate;
    private Seat[][] seatMap;

    public Flight(String flightId, Airline airline, String destination, Aircraft aircraft,
                  int departureTime, double baseFare) {
        this.flightId = flightId;
        this.airline = airline;
        this.destination = destination;
        this.aircraft = aircraft;
        this.departureTime = departureTime;
        this.baseFare = baseFare;
        this.status = FlightStatus.SCHEDULED;
        this.gate = null;
        this.seatMap = new Seat[0][0];
        if (aircraft instanceof PassengerAircraft pa) {
            this.seatMap = new Seat[pa.getRows()][pa.getColumns()];
            for (int r = 0; r < pa.getRows(); r++) {
                for (int c = 0; c < pa.getColumns(); c++) {
                    seatMap[r][c] = new Seat(r + 1, (char) ('A' + c));
                }
            }
        }
    }

    /** Orders flights by departure time (earlier first). */
    @Override
    public int compareTo(Flight other) {
        return Integer.compare(departureTime, other.departureTime);
    }

    public String getFlightId() {
        return flightId;
    }

    public double getBaseFare() {
        return baseFare;
    }

    public int getDepartureTime() {
        return departureTime;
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

    public String getDestination() {
        return destination;
    }

    public Aircraft getAircraft() {
        return aircraft;
    }

    public Gate getGate() {
        return gate;
    }

    public void setGate(Gate gate) {
        this.gate = gate;
    }

    public Seat[][] getSeatMap() {
        return seatMap;
    }

    public abstract double calculateFare();

    @Override
    public String toCsv() {
        return flightId + "," + airline.getAirlineCode() + "," + CsvConvertible.clean(destination) + ","
                + aircraft.getAircraftId() + "," + departureTime + "," + baseFare + "," + status;
    }
}
