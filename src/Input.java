import java.util.Scanner;
import java.util.function.Function;

/**
 * Reads and validates console input. A bad value prints
 * "Error in <field>: <reason>" and asks again. Typing "cancel" at any
 * prompt throws {@link Cancelled}, which sends the user back to the menu.
 */
public class Input {

    /** Thrown when the user types "cancel". */
    public static class Cancelled extends RuntimeException {
        public Cancelled() {
            super("cancelled");
        }
    }

    private final Scanner scanner = new Scanner(System.in);

    /** Reads one raw line (menu choices, PIN). Throws NoSuchElementException when input has ended. */
    public String line(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /** Yes/no question that cannot be cancelled. */
    public boolean yesNo(String question) {
        while (true) {
            String answer = line(question + " (y/n): ").toLowerCase();
            if (answer.equals("y") || answer.equals("yes")) {
                return true;
            }
            if (answer.equals("n") || answer.equals("no")) {
                return false;
            }
            System.out.println("Error: please answer y or n.");
        }
    }

    /** Asks until the parser accepts the text. The parser throws IllegalArgumentException with the reason. */
    public <T> T ask(String field, Function<String, T> parser) {
        while (true) {
            System.out.print(field + ": ");
            String line = scanner.nextLine().trim();
            if (line.equalsIgnoreCase("cancel")) {
                throw new Cancelled();
            }
            try {
                return parser.apply(line);
            } catch (IllegalArgumentException e) {
                System.out.println("Error in " + field + ": " + e.getMessage()
                        + " (type 'cancel' to go back)");
            }
        }
    }

    /** Non-empty text without commas, double quotes or line breaks. */
    public String text(String field) {
        return ask(field, s -> {
            if (s.isEmpty()) {
                throw new IllegalArgumentException("cannot be empty");
            }
            if (!CsvConvertible.isSafe(s)) {
                throw new IllegalArgumentException("commas and quotes are not allowed");
            }
            return s;
        });
    }

    /** Like text, but an empty answer is accepted and returned as "". */
    public String optionalText(String field) {
        return ask(field + " (Enter to skip)", s -> {
            if (!CsvConvertible.isSafe(s)) {
                throw new IllegalArgumentException("commas and quotes are not allowed");
            }
            return s;
        });
    }

    public String name(String field) {
        return ask(field, s -> {
            if (s.length() < 2) {
                throw new IllegalArgumentException("must be at least 2 characters");
            }
            if (!s.matches("[\\p{L} .'-]+")) {
                throw new IllegalArgumentException("'" + s + "' may only contain letters, spaces, . ' and -");
            }
            return s;
        });
    }

    public String passport(String field) {
        return ask(field, s -> {
            if (!s.matches("[A-Za-z0-9]{5,15}")) {
                throw new IllegalArgumentException("'" + s + "' must be 5-15 letters or digits, no spaces");
            }
            return s.toUpperCase();
        });
    }

    public String email(String field) {
        return ask(field, s -> {
            if (!s.matches("[^@\\s,\"]+@[^@\\s,\"]+\\.[^@\\s,\"]+")) {
                throw new IllegalArgumentException("'" + s + "' is not a valid email (example: name@mail.com)");
            }
            return s;
        });
    }

    public String phone(String field) {
        return ask(field, s -> {
            String digits = s.replaceAll("[ +()-]", "");
            if (!s.matches("[0-9 +()-]+") || digits.length() < 6 || digits.length() > 15) {
                throw new IllegalArgumentException("'" + s + "' must have 6-15 digits (spaces, + - ( ) allowed)");
            }
            return s;
        });
    }

    public int integer(String field, int min, int max) {
        return ask(field, s -> {
            int value;
            try {
                value = Integer.parseInt(s);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("'" + s + "' is not a whole number");
            }
            if (value < min || value > max) {
                throw new IllegalArgumentException(value + " is out of range, use " + min + " to " + max);
            }
            return value;
        });
    }

    public double decimal(String field, double min, double max) {
        return ask(field, s -> {
            double value;
            try {
                value = Double.parseDouble(s);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("'" + s + "' is not a number");
            }
            if (Double.isNaN(value) || value < min || value > max) {
                throw new IllegalArgumentException(s + " is out of range, use " + min + " to " + max);
            }
            return value;
        });
    }
}
