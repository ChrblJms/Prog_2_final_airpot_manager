public class PassengerAircraft extends Aircraft {

    public static final int MAX_ROWS = 40;
    public static final int MAX_SEATS_PER_ROW = 6;

    private final int rows;
    private final int seatsPerRow;

    /** Throws IllegalArgumentException if rows are not 1-40 or seats per row are not 1-6. */
    public PassengerAircraft(String aircraftId, String airlineId, String model,
                             int rows, int seatsPerRow) {
        super(aircraftId, airlineId, model);
        if (rows < 1 || rows > MAX_ROWS) {
            throw new IllegalArgumentException("rows must be 1 to " + MAX_ROWS + " (got " + rows + ")");
        }
        if (seatsPerRow < 1 || seatsPerRow > MAX_SEATS_PER_ROW) {
            throw new IllegalArgumentException("seats per row must be 1 to " + MAX_SEATS_PER_ROW
                    + " (got " + seatsPerRow + ")");
        }
        this.rows = rows;
        this.seatsPerRow = seatsPerRow;
    }

    public int getRows() {
        return rows;
    }

    public int getSeatsPerRow() {
        return seatsPerRow;
    }

    @Override
    public int getCapacity() {
        return rows * seatsPerRow;
    }

    @Override
    public String toCsv() {
        return aircraftId + "," + airlineId + "," + model + ",PASSENGER," + rows + ","
                + seatsPerRow + ",";
    }
}
