public class Seat {

    private int row;
    private char column;
    private String seatCode;
    private boolean isOccupied;
    private String bookingId;

    public Seat(int row, char column) {
        this.row = row;
        this.column = column;
        this.seatCode = row + String.valueOf(column);
        this.isOccupied = false;
        this.bookingId = null;
    }

    public String getSeatCode() {
        return seatCode;
    }

    public boolean isOccupied() {
        return isOccupied;
    }

    public boolean assignBooking(String bookingId) {
        if (isOccupied) {
            return false;
        }
        this.bookingId = bookingId;
        this.isOccupied = true;
        return true;
    }

    public void releaseSeat() {
        this.bookingId = null;
        this.isOccupied = false;
    }

    public String getDisplayLabel() {
        return isOccupied ? "[X]" : "[" + seatCode + "]";
    }
}
