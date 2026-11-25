public abstract class Aircraft implements CsvConvertible {

    protected String aircraftId;
    protected String airlineId;
    protected String model;

    public Aircraft(String aircraftId, String airlineId, String model) {
        this.aircraftId = aircraftId;
        this.airlineId = airlineId;
        this.model = model;
    }

    public String getAircraftId() {
        return aircraftId;
    }

    public String getAirlineId() {
        return airlineId;
    }

    public String getModel() {
        return model;
    }

    public abstract int getCapacity();

    /** Columns: aircraftId, airlineId, model, kind, rows, seatsPerRow, cargoCapacityKg. */
    @Override
    public abstract String toCsv();
}
