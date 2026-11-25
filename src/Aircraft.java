public abstract class Aircraft implements CsvConvertible {

    private String aircraftId;
    private String model;

    public Aircraft(String aircraftId, String model) {
        this.aircraftId = aircraftId;
        this.model = model;
    }

    public String getAircraftId() {
        return aircraftId;
    }

    public String getModel() {
        return model;
    }

    public abstract int getCapacity();

    @Override
    public abstract String toCsv();
}
