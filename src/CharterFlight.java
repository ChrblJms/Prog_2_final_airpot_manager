public class CharterFlight extends Flight {

    private String charterClientName;
    private double flatGroupFee;
    private String specialHandlingNotes;

    public CharterFlight(String flightId, Airline airline, String destination, Aircraft aircraft,
                         int departureTime, double baseFare, String charterClientName,
                         double flatGroupFee, String specialHandlingNotes) {
        super(flightId, airline, destination, aircraft, departureTime, baseFare);
        this.charterClientName = charterClientName;
        this.flatGroupFee = flatGroupFee;
        this.specialHandlingNotes = specialHandlingNotes;
    }

    /** Charters are billed as one flat fee for the whole group. */
    @Override
    public double calculateFare() {
        return flatGroupFee;
    }

    @Override
    public String toCsv() {
        return "CHARTER," + super.toCsv() + "," + CsvConvertible.clean(charterClientName) + ","
                + flatGroupFee + "," + CsvConvertible.clean(specialHandlingNotes);
    }
}
