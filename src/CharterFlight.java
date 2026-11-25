public class CharterFlight extends Flight {

    private static final double CHARTER_GROUP_FEE = 900.00;

    /** The base price is stored but not used in the fare. */
    public CharterFlight(String flightId, Airline airline, Aircraft aircraft, String destination,
                         int departureMinute, double basePrice) {
        super(flightId, airline, aircraft, destination, departureMinute, basePrice);
    }

    @Override
    public double calculateFare() {
        return CHARTER_GROUP_FEE;
    }

    @Override
    public String getFlightType() {
        return "CHARTER";
    }
}
