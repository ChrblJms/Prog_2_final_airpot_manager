public class BoardingPass {

    private Booking booking;
    private int checkInMinute;
    private int boardingMinute;

    public BoardingPass(Booking booking, int checkInMinute, int boardingMinute) {
        this.booking = booking;
        this.checkInMinute = checkInMinute;
        this.boardingMinute = boardingMinute;
    }

    public int getCheckInMinute() {
        return this.checkInMinute;
    }

    public int getBoardingMinute() {
        return this.boardingMinute;
    }

    public void print() {
        Flight f = this.booking.getFlight();
        String gate = "to be announced";
        if (f.getGate() != null)
            gate = f.getGate().getLabel();
        System.out.println("=== BOARDING PASS ===");
        System.out.println("Passenger:  " + this.booking.getPassenger().getFullName());
        System.out.println("Flight:     " + f.getFlightId() + " to " + f.getDestination());
        System.out.println("Departure:  " + Times.format(f.getDepartureMinute()));
        System.out.println("Check-in:   " + Times.format(this.checkInMinute));
        System.out.println("Boarding:   " + Times.format(this.boardingMinute));
        System.out.println("Gate:       " + gate);
        System.out.println("Seat:       " + this.booking.getSeat().getLabel());
        System.out.println("=====================");
    }
}
