import java.util.ArrayList;

public class Airport implements CsvConvertible {

    private String airportCode;
    private String airportName;
    private int currentOperatingMinute;
    private ArrayList<Terminal> terminals;
    private Gate[] gates;

    public Airport(String airportCode, String airportName, int maxGates) {
        this.airportCode = airportCode;
        this.airportName = airportName;
        this.currentOperatingMinute = 0;
        this.terminals = new ArrayList<>();
        this.gates = new Gate[maxGates];
    }

    public String getAirportCode() {
        return airportCode;
    }

    public String getAirportName() {
        return airportName;
    }

    public int getCurrentOperatingMinute() {
        return currentOperatingMinute;
    }

    public ArrayList<Terminal> getTerminals() {
        return terminals;
    }

    public void setCurrentOperatingMinute(int minute) {
        this.currentOperatingMinute = minute;
    }

    /** Not in the diagram, but needed to fill the terminals list. */
    public void addTerminal(Terminal terminal) {
        terminals.add(terminal);
    }

    /** Moves the clock forward and updates flight statuses. */
    public void advanceTime(int minutes) {
        if (minutes <= 0) {
            return;
        }
        currentOperatingMinute += minutes;
        for (Gate g : getAllGates()) {
            for (Flight f : g.getAssignedFlights()) {
                if (f.getStatus() == FlightStatus.CANCELLED) {
                    continue;
                }
                if (currentOperatingMinute >= f.getDepartureTime()) {
                    f.setStatus(FlightStatus.DEPARTED);
                } else if (currentOperatingMinute >= f.getDepartureTime() - 30) {
                    f.setStatus(FlightStatus.BOARDING);
                }
            }
        }
    }

    /** Collects every gate from all terminals (up to maxGates). */
    public Gate[] getAllGates() {
        gates = new Gate[gates.length];
        int i = 0;
        for (Terminal t : terminals) {
            for (Gate g : t.getGates()) {
                if (i < gates.length) {
                    gates[i++] = g;
                }
            }
        }
        Gate[] result = new Gate[i];
        System.arraycopy(gates, 0, result, 0, i);
        return result;
    }

    public Terminal findTerminalById(String terminalId) {
        for (Terminal t : terminals) {
            if (t.getTerminalId().equals(terminalId)) {
                return t;
            }
        }
        return null;
    }

    @Override
    public String toCsv() {
        return airportCode + "," + CsvConvertible.clean(airportName) + "," + currentOperatingMinute + "," + terminals.size();
    }
}
