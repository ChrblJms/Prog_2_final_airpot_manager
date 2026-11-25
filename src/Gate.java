import java.util.ArrayList;

public class Gate implements CsvConvertible {

    /** Minutes a gate must be free around a departure time. */
    private static final int TURNAROUND_MINUTES = 30;

    private String gateId;
    private String terminalId;
    private boolean isAvailable;
    private ArrayList<Flight> assignedFlights;

    public Gate(String gateId, String terminalId) {
        this.gateId = gateId;
        this.terminalId = terminalId;
        this.isAvailable = true;
        this.assignedFlights = new ArrayList<>();
    }

    public String getGateId() {
        return gateId;
    }

    public String getTerminalId() {
        return terminalId;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public ArrayList<Flight> getAssignedFlights() {
        return assignedFlights;
    }

    public boolean isWindowAvailable(int departureTime) {
        for (Flight f : assignedFlights) {
            if (Math.abs(f.getDepartureTime() - departureTime) < TURNAROUND_MINUTES) {
                return false;
            }
        }
        return true;
    }

    public boolean assignFlight(Flight flight) {
        if (!isWindowAvailable(flight.getDepartureTime())) {
            return false;
        }
        assignedFlights.add(flight);
        flight.setGate(this);
        isAvailable = false;
        return true;
    }

    public boolean releaseFlight(String flightId) {
        boolean removed = assignedFlights.removeIf(f -> f.getFlightId().equals(flightId));
        if (removed) {
            isAvailable = assignedFlights.isEmpty();
        }
        return removed;
    }

    @Override
    public String toCsv() {
        return gateId + "," + terminalId + "," + isAvailable + "," + assignedFlights.size();
    }
}
