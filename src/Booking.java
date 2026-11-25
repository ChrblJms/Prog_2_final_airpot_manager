import java.util.ArrayList;

public class Booking implements CsvConvertible {

    private final String bookingId;
    private final Passenger passenger;
    private final Flight flight;
    private final Seat seat;
    private final double fare;
    private boolean active;
    private boolean checkedIn;
    private int checkInMinute;          // -1 when not checked in
    private final ArrayList<Baggage> baggage = new ArrayList<>();
    private BoardingPass boardingPass;

    /** A new active booking that is not checked in. */
    public Booking(String bookingId, Passenger passenger, Flight flight, Seat seat, double fare) {
        this(bookingId, passenger, flight, seat, fare, true, false, -1);
    }

    /** Used when loading from CSV. */
    public Booking(String bookingId, Passenger passenger, Flight flight, Seat seat, double fare,
                   boolean active, boolean checkedIn, int checkInMinute) {
        this.bookingId = bookingId;
        this.passenger = passenger;
        this.flight = flight;
        this.seat = seat;
        this.fare = fare;
        this.active = active;
        this.checkedIn = checkedIn;
        this.checkInMinute = checkInMinute;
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

    public Seat getSeat() {
        return seat;
    }

    public double getFare() {
        return fare;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isCheckedIn() {
        return checkedIn;
    }

    public int getCheckInMinute() {
        return checkInMinute;
    }

    public ArrayList<Baggage> getBaggage() {
        return baggage;
    }

    public BoardingPass getBoardingPass() {
        return boardingPass;
    }

    /** Makes the booking inactive and frees its seat so it can be booked again. */
    public void cancel() {
        if (active) {
            active = false;
            seat.free();
        }
    }

    public void markCheckedIn(int minute, BoardingPass pass) {
        this.checkedIn = true;
        this.checkInMinute = minute;
        this.boardingPass = pass;
    }

    public double getBaggageFees() {
        double total = 0;
        for (Baggage b : baggage) {
            total += b.getExcessFee();
        }
        return total;
    }

    /** Columns: bookingId, passengerId, flightId, seatLabel, fare, active, checkedIn, checkInMinute. */
    @Override
    public String toCsv() {
        return bookingId + "," + passenger.getPassengerId() + "," + flight.getFlightId() + ","
                + seat.getLabel() + "," + CsvConvertible.money(fare) + ","
                + (active ? "TRUE" : "FALSE") + "," + (checkedIn ? "TRUE" : "FALSE") + ","
                + (checkInMinute < 0 ? "" : String.valueOf(checkInMinute));
    }
}
