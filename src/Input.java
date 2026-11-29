import java.util.Scanner;

// Reads and validates console input. A bad value prints "Error in <field>: <reason>"
// and the question is asked again.
public class Input {

    private Scanner scanner = new Scanner(System.in);

    // Reads one line after printing the prompt
    public String line(String prompt) {
        System.out.print(prompt);
        return this.scanner.nextLine().trim();
    }

    // Yes/no question
    public boolean yesNo(String question) {
        String answer = line(question + " (y/n): ").toLowerCase();
        while (!answer.equals("y") && !answer.equals("yes") && !answer.equals("n") && !answer.equals("no")) {
            System.out.println("Error: please answer y or n.");
            answer = line(question + " (y/n): ").toLowerCase();
        }
        return answer.equals("y") || answer.equals("yes");
    }

    // Non-empty text without commas, double quotes or line breaks
    public String text(String field) {
        String s = line(field + ": ");
        while (s.length() == 0 || !Helper.isSafe(s)) {
            if (s.length() == 0)
                System.out.println("Error in " + field + ": cannot be empty");
            else
                System.out.println("Error in " + field + ": commas and quotes are not allowed");
            s = line(field + ": ");
        }
        return s;
    }

    // Like text, but an empty answer is accepted
    public String optionalText(String field) {
        String s = line(field + " (Enter to skip): ");
        while (!Helper.isSafe(s)) {
            System.out.println("Error in " + field + ": commas and quotes are not allowed");
            s = line(field + " (Enter to skip): ");
        }
        return s;
    }

    // Letters, spaces and . ' - only, at least 2 characters
    public String name(String field) {
        String s = line(field + ": ");
        while (!isName(s)) {
            if (s.length() < 2)
                System.out.println("Error in " + field + ": must be at least 2 characters");
            else
                System.out.println("Error in " + field + ": '" + s + "' may only contain letters, spaces, . ' and -");
            s = line(field + ": ");
        }
        return s;
    }

    private boolean isName(String s) {
        if (s.length() < 2)
            return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (!Character.isLetter(c) && c != ' ' && c != '.' && c != '\'' && c != '-')
                return false;
        }
        return true;
    }

    // 5-15 letters or digits, returned in capital letters
    public String passport(String field) {
        String s = line(field + ": ");
        while (!isPassport(s)) {
            System.out.println("Error in " + field + ": '" + s + "' must be 5-15 letters or digits, no spaces");
            s = line(field + ": ");
        }
        return s.toUpperCase();
    }

    private boolean isPassport(String s) {
        if (s.length() < 5 || s.length() > 15)
            return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            boolean letter = (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z');
            boolean digit = c >= '0' && c <= '9';
            if (!letter && !digit)
                return false;
        }
        return true;
    }

    public String email(String field) {
        String s = line(field + ": ");
        while (!isEmail(s)) {
            System.out.println("Error in " + field + ": '" + s + "' is not a valid email (example: name@mail.com)");
            s = line(field + ": ");
        }
        return s;
    }

    private boolean isEmail(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == ' ' || c == ',' || c == '"' || c == '\t')
                return false;
        }
        int at = s.indexOf('@');
        if (at < 1 || at != s.lastIndexOf('@'))
            return false;
        String domain = s.substring(at + 1);
        int dot = domain.lastIndexOf('.');
        return dot >= 1 && dot < domain.length() - 1;
    }

    // 6-15 digits, spaces and + - ( ) are allowed
    public String phone(String field) {
        String s = line(field + ": ");
        while (!isPhone(s)) {
            System.out.println("Error in " + field + ": '" + s + "' must have 6-15 digits (spaces, + - ( ) allowed)");
            s = line(field + ": ");
        }
        return s;
    }

    private boolean isPhone(String s) {
        int digits = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9')
                digits++;
            else if (c != ' ' && c != '+' && c != '-' && c != '(' && c != ')')
                return false;
        }
        return digits >= 6 && digits <= 15;
    }

    // Whole number from min to max
    public int integer(String field, int min, int max) {
        String s = line(field + ": ");
        while (!Helper.isInteger(s) || Integer.parseInt(s) < min || Integer.parseInt(s) > max) {
            if (!Helper.isInteger(s))
                System.out.println("Error in " + field + ": '" + s + "' is not a whole number");
            else
                System.out.println("Error in " + field + ": " + s + " is out of range, use " + min + " to " + max);
            s = line(field + ": ");
        }
        return Integer.parseInt(s);
    }

    // Number from min to max
    public double decimal(String field, double min, double max) {
        String s = line(field + ": ");
        while (!Helper.isNumber(s) || Double.parseDouble(s) < min || Double.parseDouble(s) > max) {
            if (!Helper.isNumber(s))
                System.out.println("Error in " + field + ": '" + s + "' is not a number");
            else
                System.out.println("Error in " + field + ": " + s + " is out of range, use " + min + " to " + max);
            s = line(field + ": ");
        }
        return Double.parseDouble(s);
    }

    // DOMESTIC, INTERNATIONAL or CHARTER (any letter case)
    public String flightType(String field) {
        String s = line(field + ": ").toUpperCase();
        while (!s.equals("DOMESTIC") && !s.equals("INTERNATIONAL") && !s.equals("CHARTER")) {
            System.out.println("Error in " + field + ": '" + s + "' is not DOMESTIC, INTERNATIONAL or CHARTER");
            s = line(field + ": ").toUpperCase();
        }
        return s;
    }

    // SCHEDULED, BOARDING, DEPARTED or CANCELLED (any letter case)
    public String flightStatus(String field) {
        String s = line(field + ": ").toUpperCase();
        while (!FlightStatus.isValid(s)) {
            System.out.println("Error in " + field + ": '" + s + "' is not a flight status");
            s = line(field + ": ").toUpperCase();
        }
        return s;
    }
}
