public class FlightStatus {

    public static final String SCHEDULED = "SCHEDULED";
    public static final String BOARDING = "BOARDING";
    public static final String DEPARTED = "DEPARTED";
    public static final String CANCELLED = "CANCELLED";

    public static boolean isValid(String status) {
        return status.equals(SCHEDULED) || status.equals(BOARDING)
                || status.equals(DEPARTED) || status.equals(CANCELLED);
    }

    // Allowed moves: SCHEDULED to BOARDING or CANCELLED; BOARDING to DEPARTED or CANCELLED
    public static boolean canMove(String current, String next) {
        if (current.equals(SCHEDULED))
            return next.equals(BOARDING) || next.equals(CANCELLED);
        if (current.equals(BOARDING))
            return next.equals(DEPARTED) || next.equals(CANCELLED);
        return false;
    }
}
