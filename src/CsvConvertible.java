import java.util.Locale;

/**
 * Implemented by any class that can be saved as one CSV line.
 */
public interface CsvConvertible {

    String toCsv();

    /** True if the text can be stored in a CSV field (no comma, double quote or line break). */
    static boolean isSafe(String text) {
        return text != null && text.indexOf(',') < 0 && text.indexOf('"') < 0
                && text.indexOf('\n') < 0 && text.indexOf('\r') < 0;
    }

    /** Money or decimal text with a dot, whatever the computer's language is. */
    static String money(double value) {
        return String.format(Locale.US, "%.2f", value);
    }
}
