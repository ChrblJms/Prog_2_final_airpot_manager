public class Airport {

    public static final int MAX_TERMINALS = 50;

    private String name;
    private Terminal[] terminals = new Terminal[MAX_TERMINALS];
    private int terminalCount = 0;

    public Airport(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    public Terminal[] getTerminals() {
        return this.terminals;
    }

    public int getTerminalCount() {
        return this.terminalCount;
    }

    public void addTerminal(Terminal terminal) {
        if (this.terminalCount < MAX_TERMINALS) {
            this.terminals[this.terminalCount] = terminal;
            this.terminalCount++;
        }
    }

    public void clearTerminals() {
        this.terminals = new Terminal[MAX_TERMINALS];
        this.terminalCount = 0;
    }
}
