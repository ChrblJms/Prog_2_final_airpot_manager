import java.time.LocalTime;

/** Times are stored as minutes after midnight (08:30 = 510). */
public final class Times {

    private Times() {
    }

    public static String format(int minute) {
        return String.format("%02d:%02d", minute / 60, minute % 60);
    }

    public static int now() {
        LocalTime t = LocalTime.now();
        return t.getHour() * 60 + t.getMinute();
    }
}
