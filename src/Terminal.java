public class Terminal {

    private String name;
    private Gate[] gates;
    private CheckInCounter[] counters;

    public Terminal(String name, Gate[] gates, CheckInCounter[] counters) {
        this.name = name;
        this.gates = gates;
        this.counters = counters;
    }

    public String getName() {
        return this.name;
    }

    public Gate[] getGates() {
        return this.gates;
    }

    public CheckInCounter[] getCounters() {
        return this.counters;
    }
}
