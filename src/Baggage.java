public class Baggage implements CsvConvertible {

    private String baggageId;
    private String bookingId;
    private double weightKg;
    private double maxAllowedWeightKg;
    private double excessFeePerKg;

    public Baggage(String baggageId, String bookingId, double weightKg,
                   double maxAllowedWeightKg, double excessFeePerKg) {
        this.baggageId = baggageId;
        this.bookingId = bookingId;
        this.weightKg = weightKg;
        this.maxAllowedWeightKg = maxAllowedWeightKg;
        this.excessFeePerKg = excessFeePerKg;
    }

    public String getBaggageId() {
        return baggageId;
    }

    public String getBookingId() {
        return bookingId;
    }

    public double calculateExcessWeight() {
        return Math.max(0, weightKg - maxAllowedWeightKg);
    }

    public double calculateExcessFee() {
        return calculateExcessWeight() * excessFeePerKg;
    }

    @Override
    public String toCsv() {
        return baggageId + "," + bookingId + "," + weightKg + "," + maxAllowedWeightKg + ","
                + excessFeePerKg;
    }
}
