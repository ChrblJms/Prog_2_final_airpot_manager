// Printed reports (Figure 9). Empty results print a message instead of failing
public class OperationalReport {

    private AirportManager manager;

    public OperationalReport(AirportManager manager) {
        this.manager = manager;
    }

    public void departureBoard() {
        printBoard(this.manager.sortedSnapshot(), 0);
    }

    // Prints flights from index start of an already sorted array
    public void printBoard(Flight[] sorted, int start) {
        if (sorted.length == 0 || start < 0) {
            System.out.println("No flights.");
            return;
        }
        System.out.printf("%-7s %-14s %-14s %-6s %-6s %-10s %-8s %s\n",
                "Flight", "Type", "Destination", "Time", "Gate", "Status", "Free", "Fare");
        for (int i = start; i < sorted.length; i++) {
            Flight f = sorted[i];
            String gate = "-";
            if (f.getGate() != null)
                gate = f.getGate().getLabel();
            System.out.printf("%-7s %-14s %-14s %-6s %-6s %-10s %-8s $%s\n",
                    f.getFlightId(), f.getFlightType(), f.getDestination(),
                    Times.format(f.getDepartureMinute()), gate, f.getStatus(),
                    f.countFreeSeats() + "/" + f.getSeatCount(), Helper.money(f.calculateFare()));
        }
    }

    public void manifest(Flight flight) {
        System.out.println("=== MANIFEST " + flight.getFlightId() + " to " + flight.getDestination() + " ===");
        boolean any = false;
        Booking[] list = this.manager.bookingsOfFlight(flight);
        for (int i = 0; i < list.length; i++) {
            Booking b = list[i];
            if (b.isActive()) {
                any = true;
                String state = "not checked in";
                if (b.isCheckedIn())
                    state = "CHECKED IN";
                System.out.printf("%-5s %-22s %-8s %s\n", b.getSeat().getLabel(),
                        b.getPassenger().getFullName(), b.getBookingId(), state);
            }
        }
        if (!any)
            System.out.println("No active bookings.");
    }

    public void availableSeats(Flight flight) {
        Seat[][] seats = flight.getSeats();
        if (seats.length == 0) {
            System.out.println("This flight has no passenger seats.");
            return;
        }
        System.out.println("Free seats on " + flight.getFlightId() + " (XX = taken):");
        for (int r = 0; r < seats.length; r++) {
            for (int c = 0; c < seats[r].length; c++) {
                if (seats[r][c].isFree())
                    System.out.print(seats[r][c].getLabel());
                else
                    System.out.print("XX");
                if (c < seats[r].length - 1)
                    System.out.print("\t");
            }
            System.out.println();
        }
        System.out.println(flight.countFreeSeats() + " free of " + flight.getSeatCount());
    }

    // Percentage of seats that are occupied. 0.0 when the flight has no seats
    public double occupancy(Flight flight) {
        int total = flight.getSeatCount();
        if (total == 0)
            return 0.0;
        return (total - flight.countFreeSeats()) * 100.0 / total;
    }

    public double activeFares(Flight flight) {
        double sum = 0;
        Booking[] list = this.manager.bookingsOfFlight(flight);
        for (int i = 0; i < list.length; i++) {
            if (list[i].isActive())
                sum += list[i].getFare();
        }
        return sum;
    }

    public double bagFees(Flight flight) {
        double sum = 0;
        Booking[] list = this.manager.bookingsOfFlight(flight);
        for (int i = 0; i < list.length; i++) {
            if (list[i].isActive())
                sum += list[i].getBaggageFees();
        }
        return sum;
    }

    // Active fares plus bag fees for the flight
    public double totals(Flight flight) {
        return activeFares(flight) + bagFees(flight);
    }

    public void printTotals(Flight flight) {
        System.out.println("=== TOTALS " + flight.getFlightId() + " ===");
        System.out.println("Bookings (all):  " + this.manager.bookingsOfFlight(flight).length);
        System.out.println("Active fares:    $" + Helper.money(activeFares(flight)));
        System.out.println("Bag fees:        $" + Helper.money(bagFees(flight)));
        System.out.println("Total:           $" + Helper.money(totals(flight)));
    }
}
