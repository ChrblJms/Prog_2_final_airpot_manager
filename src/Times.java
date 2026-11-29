import java.time.LocalTime;

// Times are stored as minutes after midnight (08:30 = 510)
public class Times {

    public static String format(int minute) {
        int hours = minute / 60;
        int minutes = minute % 60;
        String text = "";
        if (hours < 10)
            text += "0";
        text += hours + ":";
        if (minutes < 10)
            text += "0";
        text += minutes;
        return text;
    }

    public static int now() {
        LocalTime t = LocalTime.now();
        return t.getHour() * 60 + t.getMinute();
    }
}
