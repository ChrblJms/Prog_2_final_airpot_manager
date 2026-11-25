public class Booking implements CsvConvertible {

    private String bookingId;
    private Passenger passenger;
    private Flight flight;
    private String seatCode;
    private double finalFare;
    private boolean isActive;
    private boolean isCheckedIn;

    public Booking(String bookingId, Passenger passenger, Flight flight, String seatCode) {
        this.bookingId = bookingId;
        this.passenger = passenger;
        this.flight = flight;
        this.seatCode = seatCode;
        this.finalFare = flight.calculateFare();
        this.isActive = true;
        this.isCheckedIn = false;
    }

    public String getBookingId() {
        return bookingId;
    }

    public Passenger getPassenger() {
        return passenger;
    }

    public Flight getFlight() {
        return flight;
    }

    public String getSeatCode() {
        return seatCode;
    }

    public double getFinalFare() {
        return finalFare;
    }

    public boolean isActive() {
        return isActive;
    }

    public boolean isCheckedIn() {
        return isCheckedIn;
    }

    public void cancelBooking() {
        this.isActive = false;
    }

    public boolean markCheckedIn() {
        if (!isActive || isCheckedIn) {
            return false;
        }
        this.isCheckedIn = true;
        return true;
    }

    @Override
    public String toCsv() {
        return bookingId + "," + passenger.getPassengerId() + "," + flight.getFlightId() + ","
                + seatCode + "," + finalFare + "," + isActive + "," + isCheckedIn;
    }
}
