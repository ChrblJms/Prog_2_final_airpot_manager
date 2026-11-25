public class Terminal {

    private final String name;
    private final Gate[] gates;
    private final CheckInCounter[] counters;

    public Terminal(String name, Gate[] gates, CheckInCounter[] counters) {
        this.name = name;
        this.gates = gates;
        this.counters = counters;
    }

    public String getName() {
        return name;
    }

    public Gate[] getGates() {
        return gates;
    }

    public CheckInCounter[] getCounters() {
        return counters;
    }
}
