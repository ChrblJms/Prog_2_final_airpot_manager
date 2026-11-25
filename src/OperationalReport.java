import java.util.ArrayList;

public class OperationalReport {

    private int generatedAtMinute;
    private int totalFlights;
    private int totalActiveBookings;
    private double averageOccupancyPercent;
    private double totalBookingRevenue;
    private double totalBaggageFees;

    public OperationalReport(int generatedAtMinute) {
        this.generatedAtMinute = generatedAtMinute;
    }

    /** Not in the diagram: lets the manager fill in the totals. */
    public void setTotals(int totalFlights, int totalActiveBookings, double averageOccupancyPercent,
                          double totalBookingRevenue, double totalBaggageFees) {
        this.totalFlights = totalFlights;
        this.totalActiveBookings = totalActiveBookings;
        this.averageOccupancyPercent = averageOccupancyPercent;
        this.totalBookingRevenue = totalBookingRevenue;
        this.totalBaggageFees = totalBaggageFees;
    }

    public double calculateOccupancyPercentage(int occupiedSeats, int totalCapacity) {
        if (totalCapacity <= 0) {
            return 0;
        }
        return occupiedSeats * 100.0 / totalCapacity;
    }

    public String formatDepartureBoard(Flight[] sortedFlights) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== DEPARTURE BOARD (t=").append(generatedAtMinute).append(") ===\n");
        sb.append(String.format("%-8s %-15s %-6s %-6s %-10s%n",
                "Flight", "Destination", "Time", "Gate", "Status"));
        for (Flight f : sortedFlights) {
            String gate = f.getGate() == null ? "TBA" : f.getGate().getGateId();
            sb.append(String.format("%-8s %-15s %-6d %-6s %-10s%n",
                    f.getFlightId(), f.getDestination(), f.getDepartureTime(), gate, f.getStatus()));
        }
        return sb.toString();
    }

    public String formatPassengerManifest(Flight flight, ArrayList<Booking> bookings) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== MANIFEST ").append(flight.getFlightId()).append(" to ")
                .append(flight.getDestination()).append(" ===\n");
        for (Booking b : bookings) {
            if (b.isActive()) {
                sb.append(String.format("%-6s %-20s %s%n", b.getSeatCode(),
                        b.getPassenger().getFullName(),
                        b.isCheckedIn() ? "CHECKED IN" : "NOT CHECKED IN"));
            }
        }
        return sb.toString();
    }

    public void printFinancialSummary() {
        System.out.println("=== FINANCIAL SUMMARY (t=" + generatedAtMinute + ") ===");
        System.out.println("Flights:            " + totalFlights);
        System.out.println("Active bookings:    " + totalActiveBookings);
        System.out.printf("Avg occupancy:      %.1f%%%n", averageOccupancyPercent);
        System.out.printf("Booking revenue:    %.2f%n", totalBookingRevenue);
        System.out.printf("Baggage fees:       %.2f%n", totalBaggageFees);
    }
}
