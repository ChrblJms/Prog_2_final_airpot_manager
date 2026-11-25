import java.util.ArrayList;

public class Airport {

    private final String name;
    private final ArrayList<Terminal> terminals = new ArrayList<>();

    public Airport(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public ArrayList<Terminal> getTerminals() {
        return terminals;
    }

    public void addTerminal(Terminal terminal) {
        terminals.add(terminal);
    }
}
