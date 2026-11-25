public class BoardingPass implements CsvConvertible {

    private String passId;
    private Booking booking;
    private int checkInTimeMinutes;
    private int boardingTimeMinutes;
    private String gateId;
    private String seatCode;

    public BoardingPass(String passId, Booking booking, int checkInTimeMinutes,
                        int boardingTimeMinutes, String gateId, String seatCode) {
        this.passId = passId;
        this.booking = booking;
        this.checkInTimeMinutes = checkInTimeMinutes;
        this.boardingTimeMinutes = boardingTimeMinutes;
        this.gateId = gateId;
        this.seatCode = seatCode;
    }

    public String getPassId() {
        return passId;
    }

    public Booking getBooking() {
        return booking;
    }

    public String generateFormattedPass() {
        return "=== BOARDING PASS ===\n"
                + "Pass ID:   " + passId + "\n"
                + "Passenger: " + booking.getPassenger().getFullName() + "\n"
                + "Flight:    " + booking.getFlight().getFlightId()
                + " to " + booking.getFlight().getDestination() + "\n"
                + "Gate:      " + gateId + "\n"
                + "Seat:      " + seatCode + "\n"
                + "Boarding:  " + boardingTimeMinutes + " min\n"
                + "=====================";
    }

    public boolean isBoardingOpen(int currentTimeMinutes) {
        return currentTimeMinutes >= boardingTimeMinutes
                && currentTimeMinutes < booking.getFlight().getDepartureTime();
    }

    @Override
    public String toCsv() {
        return passId + "," + booking.getBookingId() + "," + checkInTimeMinutes + ","
                + boardingTimeMinutes + "," + gateId + "," + seatCode;
    }
}
