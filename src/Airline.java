public class Airline implements CsvConvertible {

    public static final int MAX_FLEET = 100;

    private String airlineId;
    private String name;
    private Aircraft[] fleet = new Aircraft[MAX_FLEET];
    private int fleetCount = 0;

    public Airline(String airlineId, String name) {
        this.airlineId = airlineId;
        this.name = name;
    }

    public String getAirlineId() {
        return this.airlineId;
    }

    public String getName() {
        return this.name;
    }

    public Aircraft[] getFleet() {
        return this.fleet;
    }

    public int getFleetCount() {
        return this.fleetCount;
    }

    public void addAircraft(Aircraft aircraft) {
        if (this.fleetCount < MAX_FLEET) {
            this.fleet[this.fleetCount] = aircraft;
            this.fleetCount++;
        }
    }

    public void removeAircraft(Aircraft aircraft) {
        for (int i = 0; i < this.fleetCount; i++) {
            if (this.fleet[i] == aircraft) {
                for (int j = i; j < this.fleetCount - 1; j++)
                    this.fleet[j] = this.fleet[j + 1];
                this.fleetCount--;
                this.fleet[this.fleetCount] = null;
                return;
            }
        }
    }

    @Override
    public String toCsv() {
        return this.airlineId + "," + this.name;
    }
}
