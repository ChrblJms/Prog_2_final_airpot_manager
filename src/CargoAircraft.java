public class CargoAircraft extends Aircraft {

    private final double cargoCapacityKg;

    public CargoAircraft(String aircraftId, String airlineId, String model, double cargoCapacityKg) {
        super(aircraftId, airlineId, model);
        if (!(cargoCapacityKg > 0)) {
            throw new IllegalArgumentException("cargo capacity must be above 0 kg");
        }
        this.cargoCapacityKg = cargoCapacityKg;
    }

    public double getCargoCapacityKg() {
        return cargoCapacityKg;
    }

    /** Cargo aircraft carry no passengers. */
    @Override
    public int getCapacity() {
        return 0;
    }

    @Override
    public String toCsv() {
        return aircraftId + "," + airlineId + "," + model + ",CARGO,,,"
                + CsvConvertible.money(cargoCapacityKg);
    }
}
