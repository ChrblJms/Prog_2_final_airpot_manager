import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvManager {

    private static final Path FILE = Path.of("data", "airport.csv");

    private Airport airport;

    public CsvManager(Airport airport) {
        this.airport = airport;
    }

    /** Writes the airport, its terminals, gates and assigned flights to data/airport.csv. */
    public void saveAll() {
        List<String> lines = new ArrayList<>();
        lines.add("AIRPORT," + airport.toCsv());
        for (Terminal t : airport.getTerminals()) {
            lines.add("TERMINAL," + t.toCsv());
            for (Gate g : t.getGates()) {
                lines.add("GATE," + g.toCsv());
                for (Flight f : g.getAssignedFlights()) {
                    lines.add("FLIGHT," + f.toCsv());
                }
            }
        }
        try {
            Files.createDirectories(FILE.getParent());
            Files.write(FILE, lines);
            System.out.println("Saved " + lines.size() + " lines to " + FILE);
        } catch (IOException e) {
            System.out.println("Could not save: " + e.getMessage());
        }
    }

    /**
     * Reads data/airport.csv and restores the airport clock.
     * Rebuilding every object from CSV is not implemented yet.
     */
    public void loadAll() {
        if (!Files.exists(FILE)) {
            System.out.println("No saved data found.");
            return;
        }
        try {
            for (String line : Files.readAllLines(FILE)) {
                if (line.startsWith("AIRPORT,")) {
                    String[] parts = line.split(",");
                    airport.setCurrentOperatingMinute(Integer.parseInt(parts[3]));
                }
            }
            System.out.println("Loaded clock: minute " + airport.getCurrentOperatingMinute());
        } catch (IOException | RuntimeException e) {
            System.out.println("Could not load: " + e.getMessage());
        }
    }
}
