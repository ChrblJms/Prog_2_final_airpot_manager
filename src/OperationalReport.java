import java.util.ArrayList;

/** Printed reports (Figure 9). Empty results print a message instead of failing. */
public class OperationalReport {

    private final AirportManager manager;

    public OperationalReport(AirportManager manager) {
        this.manager = manager;
    }

    public void departureBoard() {
        printBoard(manager.sortedSnapshot(), 0);
    }

    /** Prints flights from index start of an already sorted array. */
    public void printBoard(Flight[] sorted, int start) {
        if (sorted.length == 0 || start < 0) {
            System.out.println("No flights.");
            return;
        }
        System.out.println(String.format("%-7s %-14s %-14s %-6s %-6s %-10s %-8s %s",
                "Flight", "Type", "Destination", "Time", "Gate", "Status", "Free", "Fare"));
        for (int i = start; i < sorted.length; i++) {
            Flight f = sorted[i];
            String gate = f.getGate() == null ? "-" : f.getGate().getLabel();
            System.out.println(String.format("%-7s %-14s %-14s %-6s %-6s %-10s %-8s $%s",
                    f.getFlightId(), f.getFlightType(), f.getDestination(),
                    Times.format(f.getDepartureMinute()), gate, f.getStatus(),
                    f.countFreeSeats() + "/" + f.getSeatCount(), CsvConvertible.money(f.calculateFare())));
        }
    }

    public void manifest(Flight flight) {
        System.out.println("=== MANIFEST " + flight.getFlightId() + " to " + flight.getDestination() + " ===");
        boolean any = false;
        for (Booking b : manager.bookingsOfFlight(flight)) {
            if (b.isActive()) {
                any = true;
                System.out.println(String.format("%-5s %-22s %-8s %s", b.getSeat().getLabel(),
                        b.getPassenger().getFullName(), b.getBookingId(),
                        b.isCheckedIn() ? "CHECKED IN" : "not checked in"));
            }
        }
        if (!any) {
            System.out.println("No active bookings.");
        }
    }

    public void availableSeats(Flight flight) {
        Seat[][] seats = flight.getSeats();
        if (seats.length == 0) {
            System.out.println("This flight has no passenger seats.");
            return;
        }
        System.out.println("Free seats on " + flight.getFlightId() + " (X = taken):");
        for (Seat[] row : seats) {
            StringBuilder line = new StringBuilder();
            for (Seat s : row) {
                line.append(s.isFree() ? s.getLabel() : "XX").append("\t");
            }
            System.out.println(line.toString().stripTrailing());
        }
        System.out.println(flight.countFreeSeats() + " free of " + flight.getSeatCount());
    }

    /** Percentage of seats that are occupied. 0.0 when the flight has no seats or no bookings. */
    public double occupancy(Flight flight) {
        int total = flight.getSeatCount();
        if (total == 0) {
            return 0.0;
        }
        return (total - flight.countFreeSeats()) * 100.0 / total;
    }

    public double activeFares(Flight flight) {
        double sum = 0;
        for (Booking b : manager.bookingsOfFlight(flight)) {
            if (b.isActive()) {
                sum += b.getFare();
            }
        }
        return sum;
    }

    public double bagFees(Flight flight) {
        double sum = 0;
        for (Booking b : manager.bookingsOfFlight(flight)) {
            if (b.isActive()) {
                sum += b.getBaggageFees();
            }
        }
        return sum;
    }

    /** Active fares plus bag fees for the flight. */
    public double totals(Flight flight) {
        return activeFares(flight) + bagFees(flight);
    }

    public void printTotals(Flight flight) {
        ArrayList<Booking> list = manager.bookingsOfFlight(flight);
        System.out.println("=== TOTALS " + flight.getFlightId() + " ===");
        System.out.println("Bookings (all):  " + list.size());
        System.out.println("Active fares:    $" + CsvConvertible.money(activeFares(flight)));
        System.out.println("Bag fees:        $" + CsvConvertible.money(bagFees(flight)));
        System.out.println("Total:           $" + CsvConvertible.money(totals(flight)));
    }
}
