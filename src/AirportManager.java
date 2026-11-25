import java.util.ArrayList;
import java.util.Arrays;

public class AirportManager {

    private Airport airport;
    private ArrayList<Flight> flights;
    private ArrayList<Booking> bookings;
    private ArrayList<Airline> airlines;
    private ArrayList<Baggage> baggage;

    public AirportManager(Airport airport) {
        this.airport = airport;
        this.flights = new ArrayList<>();
        this.bookings = new ArrayList<>();
        this.airlines = new ArrayList<>();
        this.baggage = new ArrayList<>();
    }

    public ArrayList<Airline> getAirlines() {
        return airlines;
    }

    public ArrayList<Baggage> getBaggage() {
        return baggage;
    }

    public void addAirline(Airline airline) {
        airlines.add(airline);
    }

    public ArrayList<Flight> getFlights() {
        return flights;
    }

    public ArrayList<Booking> getBookings() {
        return bookings;
    }

    /** Registers the flight and gives it the first free gate in any terminal. */
    public void scheduleFlight(Flight flight) {
        flights.add(flight);
        for (Terminal t : airport.getTerminals()) {
            Gate gate = t.findAvailableGate(flight.getDepartureTime());
            if (gate != null) {
                gate.assignFlight(flight);
                return;
            }
        }
    }

    /** Stores the booking and marks its seat as taken. Ignored if the seat is unavailable. */
    public void createBooking(Booking booking) {
        for (Seat[] row : booking.getFlight().getSeatMap()) {
            for (Seat seat : row) {
                if (seat.getSeatCode().equals(booking.getSeatCode())) {
                    if (seat.assignBooking(booking.getBookingId())) {
                        bookings.add(booking);
                    }
                    return;
                }
            }
        }
    }

    public boolean assignGate(Flight flight, Gate gate) {
        if (flight.getGate() != null) {
            flight.getGate().releaseFlight(flight.getFlightId());
        }
        return gate.assignFlight(flight);
    }

    /** Flights sorted by departure time, for the departure board. */
    public Flight[] getSortedFlights() {
        Flight[] sorted = flights.toArray(new Flight[0]);
        Arrays.sort(sorted, Flight::compareTo);
        return sorted;
    }

    public OperationalReport generateReport(ArrayList<Baggage> baggage) {
        OperationalReport report = new OperationalReport(airport.getCurrentOperatingMinute());
        int active = 0;
        double revenue = 0;
        for (Booking b : bookings) {
            if (b.isActive()) {
                active++;
                revenue += b.getFinalFare();
            }
        }
        int occupied = active;
        int capacity = 0;
        for (Flight f : flights) {
            capacity += f.getAircraft().getCapacity();
        }
        double fees = 0;
        for (Baggage bag : baggage) {
            fees += bag.calculateExcessFee();
        }
        report.setTotals(flights.size(), active,
                report.calculateOccupancyPercentage(occupied, capacity), revenue, fees);
        return report;
    }
}
