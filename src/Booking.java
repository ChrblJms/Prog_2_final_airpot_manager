public class Booking implements CsvConvertible {

    public static final int MAX_BAGS = 10;

    private String bookingId;
    private Passenger passenger;
    private Flight flight;
    private Seat seat;
    private double fare;
    private boolean active;
    private boolean checkedIn;
    private int checkInMinute;   // -1 when not checked in
    private Baggage[] baggage = new Baggage[MAX_BAGS];
    private int baggageCount = 0;
    private BoardingPass boardingPass;

    // A new active booking that is not checked in
    public Booking(String bookingId, Passenger passenger, Flight flight, Seat seat, double fare) {
        this(bookingId, passenger, flight, seat, fare, true, false, -1);
    }

    // Used when loading from CSV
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
        return this.bookingId;
    }

    public Passenger getPassenger() {
        return this.passenger;
    }

    public Flight getFlight() {
        return this.flight;
    }

    public Seat getSeat() {
        return this.seat;
    }

    public double getFare() {
        return this.fare;
    }

    public boolean isActive() {
        return this.active;
    }

    public boolean isCheckedIn() {
        return this.checkedIn;
    }

    public int getCheckInMinute() {
        return this.checkInMinute;
    }

    public Baggage[] getBaggage() {
        return this.baggage;
    }

    public int getBaggageCount() {
        return this.baggageCount;
    }

    public void addBaggage(Baggage bag) {
        if (this.baggageCount < MAX_BAGS) {
            this.baggage[this.baggageCount] = bag;
            this.baggageCount++;
        }
    }

    public BoardingPass getBoardingPass() {
        return this.boardingPass;
    }

    // Makes the booking inactive and frees its seat so it can be booked again
    public void cancel() {
        if (this.active) {
            this.active = false;
            this.seat.free();
        }
    }

    public void markCheckedIn(int minute, BoardingPass pass) {
        this.checkedIn = true;
        this.checkInMinute = minute;
        this.boardingPass = pass;
    }

    public double getBaggageFees() {
        double total = 0;
        for (int i = 0; i < this.baggageCount; i++)
            total += this.baggage[i].getExcessFee();
        return total;
    }

    // Columns: bookingId, passengerId, flightId, seatLabel, fare, active, checkedIn, checkInMinute
    @Override
    public String toCsv() {
        String activeText = "FALSE";
        if (this.active)
            activeText = "TRUE";
        String checkedInText = "FALSE";
        if (this.checkedIn)
            checkedInText = "TRUE";
        String minuteText = "";
        if (this.checkInMinute >= 0)
            minuteText = "" + this.checkInMinute;
        return this.bookingId + "," + this.passenger.getPassengerId() + ","
                + this.flight.getFlightId() + "," + this.seat.getLabel() + ","
                + Helper.money(this.fare) + "," + activeText + "," + checkedInText + ","
                + minuteText;
    }
}
