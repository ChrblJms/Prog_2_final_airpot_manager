public class CheckInCounter implements CsvConvertible {

    /** Check-in opens this many minutes before departure. */
    private static final int CHECK_IN_LEAD_MINUTES = 120;
    /** Boarding opens this many minutes before departure. */
    private static final int BOARDING_LEAD_MINUTES = 30;

    private String counterId;
    private String terminalId;
    private String assignedAirlineCode;
    private boolean isOpen;

    public CheckInCounter(String counterId, String terminalId) {
        this.counterId = counterId;
        this.terminalId = terminalId;
        this.assignedAirlineCode = null;
        this.isOpen = false;
    }

    public String getCounterId() {
        return counterId;
    }

    public boolean isOpen() {
        return isOpen;
    }

    public void openCounter(String airlineCode) {
        this.assignedAirlineCode = airlineCode;
        this.isOpen = true;
    }

    public void closeCounter() {
        this.assignedAirlineCode = null;
        this.isOpen = false;
    }

    /** Returns the boarding pass, or null if check-in is not possible. */
    public BoardingPass processPassengerCheckIn(Booking booking, double baggageWeight) {
        if (!isOpen || baggageWeight < 0 || !booking.isActive()) {
            return null;
        }
        Flight flight = booking.getFlight();
        if (flight.getStatus() == FlightStatus.DEPARTED || flight.getStatus() == FlightStatus.CANCELLED) {
            return null;
        }
        if (!flight.getAirline().getAirlineCode().equals(assignedAirlineCode)) {
            return null;
        }
        if (!booking.markCheckedIn()) {
            return null;
        }
        String gateId = flight.getGate() == null ? "TBA" : flight.getGate().getGateId();
        return new BoardingPass(
                "BP-" + booking.getBookingId(),
                booking,
                Math.max(0, flight.getDepartureTime() - CHECK_IN_LEAD_MINUTES),
                Math.max(0, flight.getDepartureTime() - BOARDING_LEAD_MINUTES),
                gateId,
                booking.getSeatCode());
    }

    @Override
    public String toCsv() {
        return counterId + "," + terminalId + "," + assignedAirlineCode + "," + isOpen;
    }
}
