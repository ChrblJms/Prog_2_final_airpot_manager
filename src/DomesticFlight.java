public class DomesticFlight extends Flight {

    public DomesticFlight(String flightId, Airline airline, Aircraft aircraft, String destination,
                          int departureMinute, double basePrice) {
        super(flightId, airline, aircraft, destination, departureMinute, basePrice);
    }

    @Override
    public double calculateFare() {
        return getBasePrice();
    }

    @Override
    public String getFlightType() {
        return "DOMESTIC";
    }
}
