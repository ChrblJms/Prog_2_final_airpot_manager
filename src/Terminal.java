import java.util.ArrayList;

public class Terminal implements CsvConvertible {

    private String terminalId;
    private String terminalName;
    private ArrayList<Gate> gates;
    private ArrayList<CheckInCounter> counters;

    public Terminal(String terminalId, String terminalName) {
        this.terminalId = terminalId;
        this.terminalName = terminalName;
        this.gates = new ArrayList<>();
        this.counters = new ArrayList<>();
    }

    public String getTerminalId() {
        return terminalId;
    }

    public String getTerminalName() {
        return terminalName;
    }

    public ArrayList<Gate> getGates() { return gates; }

    public void addGate(Gate gate) {
        gates.add(gate);
    }

    public ArrayList<CheckInCounter> getCounters() {
        return counters;
    }

    public void addCounter(CheckInCounter counter) {
        counters.add(counter);
    }

    /** Returns the first gate free at the given departure time, or null. */
    public Gate findAvailableGate(int departureTime) {
        for (Gate g : gates) {
            if (g.isWindowAvailable(departureTime)) {
                return g;
            }
        }
        return null;
    }

    @Override
    public String toCsv() {
        return terminalId + "," + CsvConvertible.clean(terminalName) + "," + gates.size() + "," + counters.size();
    }
}
