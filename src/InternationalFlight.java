public class InternationalFlight extends Flight {

    public static final double INTERNATIONAL_FEE = 50.00;

    public InternationalFlight(String flightId, Airline airline, Aircraft aircraft, String destination,
                               int departureMinute, double basePrice) {
        super(flightId, airline, aircraft, destination, departureMinute, basePrice);
    }

    @Override
    public double calculateFare() {
        return getBasePrice() + INTERNATIONAL_FEE;
    }

    @Override
    public String getFlightType() {
        return "INTERNATIONAL";
    }
}
