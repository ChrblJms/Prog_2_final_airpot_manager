public abstract class Aircraft implements CsvConvertible {

    private String aircraftId;
    private String airlineId;
    private String model;

    public Aircraft(String aircraftId, String airlineId, String model) {
        this.aircraftId = aircraftId;
        this.airlineId = airlineId;
        this.model = model;
    }

    public String getAircraftId() {
        return this.aircraftId;
    }

    public String getAirlineId() {
        return this.airlineId;
    }

    public String getModel() {
        return this.model;
    }

    public abstract int getRows();

    public abstract int getSeatsPerRow();

    public abstract int getCapacity();

    // Columns: aircraftId, airlineId, model, kind, rows, seatsPerRow, cargoCapacityKg
    public abstract String toCsv();
}
