import java.util.ArrayList;

public class Gate implements CsvConvertible {

    /** A gate is occupied from (departure - 30) up to, but not including, the departure. */
    public static final int OCCUPANCY_MINUTES = 30;

    private final String gateId;
    private final String terminalName;
    private final String label;
    private final ArrayList<Flight> flights = new ArrayList<>();

    public Gate(String gateId, String terminalName, String label) {
        this.gateId = gateId;
        this.terminalName = terminalName;
        this.label = label;
    }

    public String getGateId() {
        return gateId;
    }

    public String getTerminalName() {
        return terminalName;
    }

    public String getLabel() {
        return label;
    }

    public ArrayList<Flight> getFlights() {
        return flights;
    }

    /** True if no assigned flight's interval overlaps [start, end). Touching intervals do not overlap. */
    public boolean isFree(int start, int end) {
        return isFree(start, end, null);
    }

    /** Same as isFree(start, end) but ignores one flight (used when that flight itself is being changed). */
    public boolean isFree(int start, int end, Flight ignore) {
        for (Flight f : flights) {
            if (f == ignore) {
                continue;
            }
            int fs = f.getDepartureMinute() - OCCUPANCY_MINUTES;
            int fe = f.getDepartureMinute();
            if (start < fe && fs < end) {
                return false;
            }
        }
        return true;
    }

    /** Called by Flight.assignGate only. */
    void attach(Flight flight) {
        if (!flights.contains(flight)) {
            flights.add(flight);
        }
    }

    /** Called by Flight.assignGate only. */
    void detach(Flight flight) {
        flights.remove(flight);
    }

    @Override
    public String toCsv() {
        return gateId + "," + terminalName + "," + label;
    }
}
