/**
 * Implemented by any class that can be saved as one CSV line.
 */
public interface CsvConvertible {

    String toCsv();

    /** Makes free text safe to store in a CSV field (no commas or line breaks). */
    static String clean(String text) {
        if (text == null) {
            return "";
        }
        return text.replace(',', ';').replace('\n', ' ').replace('\r', ' ');
    }
}
