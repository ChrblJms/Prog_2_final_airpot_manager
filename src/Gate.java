public class Gate implements CsvConvertible {

    // A gate is occupied from (departure - 30) up to, but not including, the departure
    public static final int OCCUPANCY_MINUTES = 30;
    public static final int MAX_FLIGHTS = 200;

    private String gateId;
    private String terminalName;
    private String label;
    private Flight[] flights = new Flight[MAX_FLIGHTS];
    private int flightCount = 0;

    public Gate(String gateId, String terminalName, String label) {
        this.gateId = gateId;
        this.terminalName = terminalName;
        this.label = label;
    }

    public String getGateId() {
        return this.gateId;
    }

    public String getTerminalName() {
        return this.terminalName;
    }

    public String getLabel() {
        return this.label;
    }

    public Flight[] getFlights() {
        return this.flights;
    }

    public int getFlightCount() {
        return this.flightCount;
    }

    // True if no assigned flight overlaps [start, end). Touching intervals do not overlap
    public boolean isFree(int start, int end) {
        return isFree(start, end, null);
    }

    // Same as above but ignores one flight (used when that flight itself is being changed)
    public boolean isFree(int start, int end, Flight ignore) {
        for (int i = 0; i < this.flightCount; i++) {
            Flight f = this.flights[i];
            if (f != ignore) {
                int fs = f.getDepartureMinute() - OCCUPANCY_MINUTES;
                int fe = f.getDepartureMinute();
                if (start < fe && fs < end)
                    return false;
            }
        }
        return true;
    }

    // Called by Flight.assignGate only
    public void attach(Flight flight) {
        for (int i = 0; i < this.flightCount; i++) {
            if (this.flights[i] == flight)
                return;
        }
        if (this.flightCount < MAX_FLIGHTS) {
            this.flights[this.flightCount] = flight;
            this.flightCount++;
        }
    }

    // Called by Flight.assignGate only
    public void detach(Flight flight) {
        for (int i = 0; i < this.flightCount; i++) {
            if (this.flights[i] == flight) {
                for (int j = i; j < this.flightCount - 1; j++)
                    this.flights[j] = this.flights[j + 1];
                this.flightCount--;
                this.flights[this.flightCount] = null;
                return;
            }
        }
    }

    @Override
    public String toCsv() {
        return this.gateId + "," + this.terminalName + "," + this.label;
    }
}
