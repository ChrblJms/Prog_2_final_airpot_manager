public class PassengerAircraft extends Aircraft {

    private int rows;
    private int columns;
    private int totalSeats;
    private boolean hasBusinessClass;

    public PassengerAircraft(String aircraftId, String model, int rows, int columns,
                             boolean hasBusinessClass) {
        super(aircraftId, model);
        this.rows = rows;
        this.columns = columns;
        this.totalSeats = rows * columns;
        this.hasBusinessClass = hasBusinessClass;
    }

    public int getRows() {
        return rows;
    }

    public int getColumns() {
        return columns;
    }

    public int getTotalCapacity() {
        return totalSeats;
    }

    public boolean isValidSeatPosition(int row, int col) {
        return row >= 1 && row <= rows && col >= 0 && col < columns;
    }

    @Override
    public int getCapacity() {
        return totalSeats;
    }

    @Override
    public String toCsv() {
        return "PASSENGER," + getAircraftId() + "," + CsvConvertible.clean(getModel()) + "," + rows + "," + columns
                + "," + hasBusinessClass;
    }
}
