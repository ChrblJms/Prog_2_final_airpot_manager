public class Baggage implements CsvConvertible {

    public static final double FREE_KG = 20;
    public static final double FEE_PER_KG = 10;
    public static final double MAX_KG = 32;

    private final String baggageId;
    private final Booking booking;
    private final double weightKg;
    private final double excessFee;

    /** Throws IllegalArgumentException if the weight is not a number from 0 to 32 kg. */
    public Baggage(String baggageId, Booking booking, double weightKg) {
        if (Double.isNaN(weightKg) || weightKg < 0 || weightKg > MAX_KG) {
            throw new IllegalArgumentException("weight must be 0 to " + (int) MAX_KG + " kg");
        }
        this.baggageId = baggageId;
        this.booking = booking;
        this.weightKg = weightKg;
        this.excessFee = calculateFee(weightKg);
    }

    /** max(0, weight - 20) x 10 */
    public double calculateFee(double weight) {
        return Math.max(0, weight - FREE_KG) * FEE_PER_KG;
    }

    public String getBaggageId() {
        return baggageId;
    }

    public Booking getBooking() {
        return booking;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public double getExcessFee() {
        return excessFee;
    }

    @Override
    public String toCsv() {
        return baggageId + "," + booking.getBookingId() + "," + CsvConvertible.money(weightKg)
                + "," + CsvConvertible.money(excessFee);
    }
}
