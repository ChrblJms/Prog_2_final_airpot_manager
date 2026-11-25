public class DomesticFlight extends Flight {

    private String regionCode;
    private double domesticTaxRate;

    public DomesticFlight(String flightId, Airline airline, String destination, Aircraft aircraft,
                          int departureTime, double baseFare, String regionCode,
                          double domesticTaxRate) {
        super(flightId, airline, destination, aircraft, departureTime, baseFare);
        this.regionCode = regionCode;
        this.domesticTaxRate = domesticTaxRate;
    }

    /** Base fare plus domestic tax (rate as a fraction, e.g. 0.10 = 10%). */
    @Override
    public double calculateFare() {
        return getBaseFare() * (1 + domesticTaxRate);
    }

    @Override
    public String toCsv() {
        return "DOMESTIC," + super.toCsv() + "," + regionCode + "," + domesticTaxRate;
    }
}
