public class CargoAircraft extends Aircraft {

    private double maxCargoWeightKg;
    private double currentCargoWeightKg;
    private int cargoCompartments;

    public CargoAircraft(String aircraftId, String model, double maxCargoWeightKg,
                         int cargoCompartments) {
        super(aircraftId, model);
        this.maxCargoWeightKg = maxCargoWeightKg;
        this.currentCargoWeightKg = 0;
        this.cargoCompartments = cargoCompartments;
    }

    public boolean canLoadWeight(double weight) {
        return weight > 0 && currentCargoWeightKg + weight <= maxCargoWeightKg;
    }

    public boolean addCargoLoad(double weight) {
        if (!canLoadWeight(weight)) {
            return false;
        }
        currentCargoWeightKg += weight;
        return true;
    }

    public double getRemainingCapacityKg() {
        return maxCargoWeightKg - currentCargoWeightKg;
    }

    /** Cargo aircraft carry no passengers. */
    @Override
    public int getCapacity() {
        return 0;
    }

    @Override
    public String toCsv() {
        return "CARGO," + getAircraftId() + "," + CsvConvertible.clean(getModel()) + "," + maxCargoWeightKg + ","
                + currentCargoWeightKg + "," + cargoCompartments;
    }
}
