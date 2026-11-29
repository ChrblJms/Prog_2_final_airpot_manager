public class Helper {

    // True if the text can be stored in a CSV field (no comma, double quote or line break)
    public static boolean isSafe(String text) {
        return text != null && text.indexOf(',') < 0 && text.indexOf('"') < 0
                && text.indexOf('\n') < 0 && text.indexOf('\r') < 0;
    }

    // Writes a number with 2 decimals and a dot (used for the CSV files)
    public static String money(double value) {
        int cents = (int) Math.round(value * 100);
        int whole = cents / 100;
        int rest = cents % 100;
        if (rest < 10)
            return whole + ".0" + rest;
        return whole + "." + rest;
    }

    // True if the text is a whole number such as 25 or -3
    public static boolean isInteger(String text) {
        if (text == null || text.length() == 0 || text.length() > 9)
            return false;
        int start = 0;
        if (text.charAt(0) == '-')
            start = 1;
        if (start == text.length())
            return false;
        for (int i = start; i < text.length(); i++) {
            if (text.charAt(i) < '0' || text.charAt(i) > '9')
                return false;
        }
        return true;
    }

    // True if the text is a number such as 12, 12.5 or -3.25
    public static boolean isNumber(String text) {
        if (text == null || text.length() == 0 || text.length() > 15)
            return false;
        int start = 0;
        if (text.charAt(0) == '-')
            start = 1;
        int digits = 0;
        int dots = 0;
        for (int i = start; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '.')
                dots++;
            else if (c >= '0' && c <= '9')
                digits++;
            else
                return false;
        }
        return digits > 0 && dots <= 1;
    }
}
