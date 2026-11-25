public class InternationalFlight extends Flight {

    private double internationalServiceFee;
    private boolean passportRequired;
    private String destinationCountry;

    public InternationalFlight(String flightId, Airline airline, String destination,
                               Aircraft aircraft, int departureTime, double baseFare,
                               double internationalServiceFee, boolean passportRequired,
                               String destinationCountry) {
        super(flightId, airline, destination, aircraft, departureTime, baseFare);
        this.internationalServiceFee = internationalServiceFee;
        this.passportRequired = passportRequired;
        this.destinationCountry = destinationCountry;
    }

    public boolean isPassportRequired() {
        return passportRequired;
    }

    @Override
    public double calculateFare() {
        return getBaseFare() + internationalServiceFee;
    }

    @Override
    public String toCsv() {
        return "INTERNATIONAL," + super.toCsv() + "," + internationalServiceFee + ","
                + passportRequired + "," + CsvConvertible.clean(destinationCountry);
    }
}
