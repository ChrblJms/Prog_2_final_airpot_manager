import java.util.ArrayList;

public class Airline implements CsvConvertible {

    private String airlineCode;
    private String airlineName;
    private ArrayList<Aircraft> fleet;

    public Airline(String airlineCode, String airlineName) {
        this.airlineCode = airlineCode;
        this.airlineName = airlineName;
        this.fleet = new ArrayList<>();
    }

    public String getAirlineCode() {
        return airlineCode;
    }

    public String getAirlineName() {
        return airlineName;
    }

    public ArrayList<Aircraft> getFleet() {
        return fleet;
    }

    public void addAircraft(Aircraft aircraft) {
        fleet.add(aircraft);
    }

    public boolean removeAircraft(String aircraftId) {
        return fleet.removeIf(a -> a.getAircraftId().equals(aircraftId));
    }

    public Aircraft findAircraftById(String aircraftId) {
        for (Aircraft a : fleet) {
            if (a.getAircraftId().equals(aircraftId)) {
                return a;
            }
        }
        return null;
    }

    @Override
    public String toCsv() {
        return airlineCode + "," + CsvConvertible.clean(airlineName) + "," + fleet.size();
    }
}
