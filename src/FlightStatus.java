public enum FlightStatus {
    SCHEDULED,
    BOARDING,
    DEPARTED,
    CANCELLED;

    /** Allowed moves: SCHEDULED to BOARDING or CANCELLED; BOARDING to DEPARTED or CANCELLED. */
    public boolean canMoveTo(FlightStatus next) {
        return switch (this) {
            case SCHEDULED -> next == BOARDING || next == CANCELLED;
            case BOARDING -> next == DEPARTED || next == CANCELLED;
            default -> false;
        };
    }
}
