public class CargoAircraft extends Aircraft {

    public static final double MAX_CARGO_KG = 1000000;

    private double cargoCapacityKg;

    // cargo capacity must be above 0 (the manager checks this before creating the aircraft)
    public CargoAircraft(String aircraftId, String airlineId, String model, double cargoCapacityKg) {
        super(aircraftId, airlineId, model);
        this.cargoCapacityKg = cargoCapacityKg;
    }

    public double getCargoCapacityKg() {
        return this.cargoCapacityKg;
    }

    // Cargo aircraft have no passenger seats
    @Override
    public int getRows() {
        return 0;
    }

    @Override
    public int getSeatsPerRow() {
        return 0;
    }

    @Override
    public int getCapacity() {
        return 0;
    }

    @Override
    public String toCsv() {
        return getAircraftId() + "," + getAirlineId() + "," + getModel() + ",CARGO,,,"
                + Helper.money(this.cargoCapacityKg);
    }
}
