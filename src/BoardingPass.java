public class BoardingPass {

    private final Booking booking;
    private final int checkInMinute;
    private final int boardingMinute;

    public BoardingPass(Booking booking, int checkInMinute, int boardingMinute) {
        this.booking = booking;
        this.checkInMinute = checkInMinute;
        this.boardingMinute = boardingMinute;
    }

    public int getCheckInMinute() {
        return checkInMinute;
    }

    public int getBoardingMinute() {
        return boardingMinute;
    }

    public void print() {
        Flight f = booking.getFlight();
        String gate = f.getGate() == null ? "to be announced" : f.getGate().getLabel();
        System.out.println("=== BOARDING PASS ===");
        System.out.println("Passenger:  " + booking.getPassenger().getFullName());
        System.out.println("Flight:     " + f.getFlightId() + " to " + f.getDestination());
        System.out.println("Departure:  " + Times.format(f.getDepartureMinute()));
        System.out.println("Check-in:   " + Times.format(checkInMinute));
        System.out.println("Boarding:   " + Times.format(boardingMinute));
        System.out.println("Gate:       " + gate);
        System.out.println("Seat:       " + booking.getSeat().getLabel());
        System.out.println("=====================");
    }
}
