public class PassengerAircraft extends Aircraft {

    public static final int MAX_ROWS = 40;
    public static final int MAX_SEATS_PER_ROW = 6;

    private int rows;
    private int seatsPerRow;

    // rows must be 1-40 and seats per row 1-6 (the manager checks this before creating the aircraft)
    public PassengerAircraft(String aircraftId, String airlineId, String model,
                             int rows, int seatsPerRow) {
        super(aircraftId, airlineId, model);
        this.rows = rows;
        this.seatsPerRow = seatsPerRow;
    }

    @Override
    public int getRows() {
        return this.rows;
    }

    @Override
    public int getSeatsPerRow() {
        return this.seatsPerRow;
    }

    @Override
    public int getCapacity() {
        return this.rows * this.seatsPerRow;
    }

    @Override
    public String toCsv() {
        return getAircraftId() + "," + getAirlineId() + "," + getModel() + ",PASSENGER,"
                + this.rows + "," + this.seatsPerRow + ",";
    }
}
