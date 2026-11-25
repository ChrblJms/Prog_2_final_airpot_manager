import java.util.ArrayList;

public class Airline implements CsvConvertible {

    private final String airlineId;
    private final String name;
    private final ArrayList<Aircraft> fleet = new ArrayList<>();

    public Airline(String airlineId, String name) {
        this.airlineId = airlineId;
        this.name = name;
    }

    public String getAirlineId() {
        return airlineId;
    }

    public String getName() {
        return name;
    }

    public ArrayList<Aircraft> getFleet() {
        return fleet;
    }

    public void addAircraft(Aircraft aircraft) {
        fleet.add(aircraft);
    }

    @Override
    public String toCsv() {
        return airlineId + "," + name;
    }
}
