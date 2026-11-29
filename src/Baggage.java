public class Baggage implements CsvConvertible {

    public static final double FREE_KG = 20;
    public static final double FEE_PER_KG = 10;
    public static final double MAX_KG = 32;

    private String baggageId;
    private Booking booking;
    private double weightKg;
    private double excessFee;

    // The weight must be from 0 to 32 kg (checked before the bag is created)
    public Baggage(String baggageId, Booking booking, double weightKg) {
        this.baggageId = baggageId;
        this.booking = booking;
        this.weightKg = weightKg;
        this.excessFee = calculateFee(weightKg);
    }

    // max(0, weight - 20) x 10
    public double calculateFee(double weight) {
        return Math.max(0, weight - FREE_KG) * FEE_PER_KG;
    }

    public String getBaggageId() {
        return this.baggageId;
    }

    public Booking getBooking() {
        return this.booking;
    }

    public double getWeightKg() {
        return this.weightKg;
    }

    public double getExcessFee() {
        return this.excessFee;
    }

    @Override
    public String toCsv() {
        return this.baggageId + "," + this.booking.getBookingId() + ","
                + Helper.money(this.weightKg) + "," + Helper.money(this.excessFee);
    }
}
