import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Scanner;

// Saves and loads the seven CSV files in the data folder (Figures 1 and 10).
// Load order: airlines, aircraft, gates, passengers, flights, bookings, baggage.
public class CsvManager {

    public static final String DIR = "data";
    public static final String[] NAMES = {
            "airlines", "aircraft", "gates", "passengers", "flights", "bookings", "baggage"};
    public static final String[] HEADERS = {
            "airlineId,name",
            "aircraftId,airlineId,model,kind,rows,seatsPerRow,cargoCapacityKg",
            "gateId,terminalName,gateLabel",
            "passengerId,fullName,passportNo,email,phone",
            "flightId,flightType,airlineId,aircraftId,destination,departureMinute,gateId,status,basePrice",
            "bookingId,passengerId,flightId,seatLabel,fare,active,checkedIn,checkInMinute",
            "baggageId,bookingId,weightKg,excessFee"};

    private Input in;

    public CsvManager(Input in) {
        this.in = in;
    }

    // ---- saving --------------------------------------------------------

    // Number of records in file number i
    private int recordCount(AirportManager m, int i) {
        if (i == 0)
            return m.getAirlineCount();
        if (i == 1)
            return m.getAircraftCount();
        if (i == 2)
            return m.getGateCount();
        if (i == 3)
            return m.getPassengerCount();
        if (i == 4)
            return m.getFlightCount();
        if (i == 5)
            return m.getBookingCount();
        return m.getBaggageCount();
    }

    // The CSV line of record n of file number i
    private String recordLine(AirportManager m, int i, int n) {
        if (i == 0)
            return m.getAirlines()[n].toCsv();
        if (i == 1)
            return m.getAircraft()[n].toCsv();
        if (i == 2)
            return m.getGates()[n].toCsv();
        if (i == 3)
            return m.getPassengers()[n].toCsv();
        if (i == 4)
            return m.getFlights()[n].toCsv();
        if (i == 5)
            return m.getBookings()[n].toCsv();
        return m.getBaggage()[n].toCsv();
    }

    private int countCommas(String text) {
        int count = 0;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == ',')
                count++;
        }
        return count;
    }

    // Writes all files to .tmp copies first, then renames them over the old files
    public boolean saveAll(AirportManager m) {
        // Build all the lines first. Text fields must not contain quotes or line breaks,
        // and commas would shift the columns
        String[][] files = new String[NAMES.length][];
        for (int i = 0; i < NAMES.length; i++) {
            int count = recordCount(m, i);
            files[i] = new String[count + 1];
            files[i][0] = HEADERS[i];
            int expectedCommas = countCommas(HEADERS[i]);
            for (int n = 0; n < count; n++) {
                String line = recordLine(m, i, n);
                files[i][n + 1] = line;
                if (line.indexOf('"') >= 0 || line.indexOf('\n') >= 0 || line.indexOf('\r') >= 0
                        || countCommas(line) != expectedCommas) {
                    System.out.println("Save failed: " + NAMES[i] + ".csv record " + (n + 1)
                            + " has a comma, quote or line break in a text field: " + line);
                    return false;
                }
            }
        }

        File folder = new File(DIR);
        folder.mkdirs();
        try {
            for (int i = 0; i < NAMES.length; i++) {
                PrintWriter out = new PrintWriter(new File(folder, NAMES[i] + ".csv.tmp"));
                for (int n = 0; n < files[i].length; n++)
                    out.println(files[i][n]);
                out.close();
            }
        } catch (FileNotFoundException e) {
            deleteTemps();
            System.out.println("Save failed, previous files unchanged: " + e.getMessage());
            return false;
        }
        for (int i = 0; i < NAMES.length; i++) {
            File target = new File(folder, NAMES[i] + ".csv");
            File temp = new File(folder, NAMES[i] + ".csv.tmp");
            target.delete();
            if (!temp.renameTo(target)) {
                System.out.println("Save failed: could not replace " + target.getPath());
                deleteTemps();
                return false;
            }
        }
        System.out.println("Saved 7 files to " + DIR + ".");
        return true;
    }

    private void deleteTemps() {
        for (int i = 0; i < NAMES.length; i++)
            new File(DIR, NAMES[i] + ".csv.tmp").delete();
    }

    // ---- loading -------------------------------------------------------

    // Reads all the lines of a file. Returns null if the file cannot be read
    private String[] readLines(File file) {
        try {
            Scanner reader = new Scanner(file);
            int count = 0;
            while (reader.hasNextLine()) {
                reader.nextLine();
                count++;
            }
            reader.close();
            String[] lines = new String[count];
            reader = new Scanner(file);
            for (int i = 0; i < count; i++)
                lines[i] = reader.nextLine();
            reader.close();
            return lines;
        } catch (FileNotFoundException e) {
            return null;
        }
    }

    // Splits a line at the commas and keeps empty fields (also at the end of the line)
    private String[] splitLine(String line) {
        String[] fields = new String[countCommas(line) + 1];
        int start = 0;
        for (int i = 0; i < fields.length - 1; i++) {
            int comma = line.indexOf(',', start);
            fields[i] = line.substring(start, comma);
            start = comma + 1;
        }
        fields[fields.length - 1] = line.substring(start);
        return fields;
    }

    // Loads everything into the (empty) manager. A missing file prints a message and asks whether to
    // start with that file empty; answering no returns false and the program should exit
    public boolean loadAll(AirportManager m) {
        m.clearAll();
        int skipped = 0;
        for (int i = 0; i < NAMES.length; i++) {
            File file = new File(DIR, NAMES[i] + ".csv");
            String[] lines = null;
            if (file.exists())
                lines = readLines(file);
            boolean missing = false;
            if (lines == null) {
                System.out.println("Cannot read " + file.getPath() + ": file not found");
                if (!in.yesNo("Start with an empty " + NAMES[i] + ".csv?"))
                    return false;
                missing = true;
                lines = new String[0];
            }
            if (!missing && (lines.length == 0 || !lines[0].trim().equals(HEADERS[i])))
                System.out.println(NAMES[i] + ".csv line 1: unexpected header (treated as the header row)");
            for (int n = 1; n < lines.length; n++) {
                if (lines[n].trim().length() > 0) {
                    String[] f = splitLine(lines[n]);
                    String error;
                    if (i == 0)
                        error = loadAirline(m, f);
                    else if (i == 1)
                        error = loadAircraft(m, f);
                    else if (i == 2)
                        error = loadGate(m, f);
                    else if (i == 3)
                        error = loadPassenger(m, f);
                    else if (i == 4)
                        error = loadFlight(m, f);
                    else if (i == 5)
                        error = loadBooking(m, f);
                    else
                        error = loadBaggage(m, f);
                    if (error != null) {
                        System.out.println(NAMES[i] + ".csv line " + (n + 1) + ": " + error + " - row skipped");
                        skipped++;
                    }
                }
            }
            if (i == 2)
                m.rebuildTerminals();
        }
        m.rebuildTerminals();
        m.sortFlights();
        String extra = "";
        if (skipped > 0)
            extra = " (" + skipped + " rows skipped)";
        System.out.println("Loaded: " + m.getAirlineCount() + " airlines, " + m.getAircraftCount()
                + " aircraft, " + m.getGateCount() + " gates, " + m.getPassengerCount()
                + " passengers, " + m.getFlightCount() + " flights, " + m.getBookingCount()
                + " bookings, " + m.getBaggageCount() + " bags" + extra + ".");
        return true;
    }

    // ---- row loaders: each returns null if the row was loaded, otherwise the reason ----

    private String countError(int expected, int found) {
        return "expected " + expected + " fields but found " + found;
    }

    // Reason why the text is not a whole number from min to max, or null if it is
    private String integerError(String value, String field, int min, int max) {
        if (!Helper.isInteger(value.trim()))
            return field + " '" + value + "' is not a whole number";
        int n = Integer.parseInt(value.trim());
        if (n < min || n > max)
            return field + " " + n + " is outside " + min + " to " + max;
        return null;
    }

    // Reason why the text is not a number of 0 or more, or null if it is
    private String numberError(String value, String field) {
        if (!Helper.isNumber(value.trim()) || Double.parseDouble(value.trim()) < 0)
            return field + " '" + value + "' is not a valid non-negative number";
        return null;
    }

    private String loadAirline(AirportManager m, String[] f) {
        if (f.length != 2)
            return countError(2, f.length);
        String id = f[0].trim();
        String name = f[1].trim();
        if (id.length() == 0)
            return "airlineId is empty";
        if (name.length() == 0)
            return "name is empty";
        if (m.findAirline(id) != null)
            return "duplicate airlineId " + id;
        if (!m.addAirlineRecord(new Airline(id, name)))
            return m.getLastError();
        return null;
    }

    private String loadAircraft(AirportManager m, String[] f) {
        if (f.length != 7)
            return countError(7, f.length);
        String id = f[0].trim();
        String airlineId = f[1].trim();
        String model = f[2].trim();
        if (id.length() == 0)
            return "aircraftId is empty";
        if (airlineId.length() == 0)
            return "airlineId is empty";
        if (model.length() == 0)
            return "model is empty";
        if (m.findAircraft(id) != null)
            return "duplicate aircraftId " + id;
        Airline airline = m.findAirline(airlineId);
        if (airline == null)
            return "unknown airlineId " + airlineId;
        Aircraft plane;
        if (f[3].equals("PASSENGER")) {
            String error = integerError(f[4], "rows", 1, PassengerAircraft.MAX_ROWS);
            if (error != null)
                return error;
            error = integerError(f[5], "seatsPerRow", 1, PassengerAircraft.MAX_SEATS_PER_ROW);
            if (error != null)
                return error;
            plane = new PassengerAircraft(id, airlineId, model,
                    Integer.parseInt(f[4].trim()), Integer.parseInt(f[5].trim()));
        } else if (f[3].equals("CARGO")) {
            String error = numberError(f[6], "cargoCapacityKg");
            if (error != null)
                return error;
            double capacity = Double.parseDouble(f[6].trim());
            if (capacity <= 0 || capacity > CargoAircraft.MAX_CARGO_KG)
                return "cargoCapacityKg must be above 0 and at most " + (int) CargoAircraft.MAX_CARGO_KG;
            plane = new CargoAircraft(id, airlineId, model, capacity);
        } else {
            return "kind must be PASSENGER or CARGO (found '" + f[3] + "')";
        }
        if (!m.addAircraftRecord(plane))
            return m.getLastError();
        airline.addAircraft(plane);
        return null;
    }

    private String loadGate(AirportManager m, String[] f) {
        if (f.length != 3)
            return countError(3, f.length);
        String id = f[0].trim();
        String terminal = f[1].trim();
        String label = f[2].trim();
        if (id.length() == 0)
            return "gateId is empty";
        if (terminal.length() == 0)
            return "terminalName is empty";
        if (label.length() == 0)
            return "gateLabel is empty";
        if (m.findGate(id) != null)
            return "duplicate gateId " + id;
        if (!m.addGate(new Gate(id, terminal, label)))
            return m.getLastError();
        return null;
    }

    private String loadPassenger(AirportManager m, String[] f) {
        if (f.length != 5)
            return countError(5, f.length);
        String id = f[0].trim();
        if (id.length() == 0)
            return "passengerId is empty";
        if (f[1].trim().length() == 0)
            return "fullName is empty";
        if (f[2].trim().length() == 0)
            return "passportNo is empty";
        if (f[3].trim().length() == 0)
            return "email is empty";
        if (f[4].trim().length() == 0)
            return "phone is empty";
        if (m.findPassenger(id) != null)
            return "duplicate passengerId " + id;
        Passenger p = new Passenger(id, f[1].trim(), f[2].trim(), f[3].trim(), f[4].trim());
        if (!m.addPassengerRecord(p))
            return m.getLastError();
        return null;
    }

    private String loadFlight(AirportManager m, String[] f) {
        if (f.length != 9)
            return countError(9, f.length);
        String id = f[0].trim();
        if (id.length() == 0)
            return "flightId is empty";
        if (m.findFlight(id) != null)
            return "duplicate flightId " + id;
        Airline airline = m.findAirline(f[2]);
        if (airline == null)
            return "unknown airlineId " + f[2];
        Aircraft plane = m.findAircraft(f[3]);
        if (plane == null)
            return "unknown aircraftId " + f[3];
        if (!plane.getAirlineId().equals(airline.getAirlineId()))
            return "aircraft " + f[3] + " belongs to another airline";
        String destination = f[4].trim();
        if (destination.length() == 0)
            return "destination is empty";
        String error = integerError(f[5], "departureMinute", Flight.MIN_DEPARTURE, Flight.MAX_DEPARTURE);
        if (error != null)
            return error;
        int departure = Integer.parseInt(f[5].trim());
        if (!FlightStatus.isValid(f[7]))
            return "status '" + f[7] + "' is not a valid flight status";
        error = numberError(f[8], "basePrice");
        if (error != null)
            return error;
        double price = Double.parseDouble(f[8].trim());
        Flight flight;
        if (f[1].equals("DOMESTIC"))
            flight = new DomesticFlight(id, airline, plane, destination, departure, price);
        else if (f[1].equals("INTERNATIONAL"))
            flight = new InternationalFlight(id, airline, plane, destination, departure, price);
        else if (f[1].equals("CHARTER"))
            flight = new CharterFlight(id, airline, plane, destination, departure, price);
        else
            return "flightType '" + f[1] + "' is not DOMESTIC, INTERNATIONAL or CHARTER";
        flight.setStatus(f[7]);
        Gate gate = null;
        if (f[6].length() > 0) {
            gate = m.findGate(f[6]);
            if (gate == null)
                return "unknown gateId " + f[6];
            if (!gate.isFree(departure - Gate.OCCUPANCY_MINUTES, departure))
                return "gate " + f[6] + " overlaps another flight";
        }
        if (!m.addFlightRecord(flight))
            return m.getLastError();
        flight.assignGate(gate);
        return null;
    }

    private String loadBooking(AirportManager m, String[] f) {
        if (f.length != 8)
            return countError(8, f.length);
        String id = f[0].trim();
        if (id.length() == 0)
            return "bookingId is empty";
        if (m.findBooking(id) != null)
            return "duplicate bookingId " + id;
        Passenger passenger = m.findPassenger(f[1]);
        if (passenger == null)
            return "unknown passengerId " + f[1];
        Flight flight = m.findFlight(f[2]);
        if (flight == null)
            return "unknown flightId " + f[2];
        Seat seat = flight.findSeat(f[3]);
        if (seat == null)
            return "seat '" + f[3] + "' is not valid on flight " + f[2];
        String error = numberError(f[4], "fare");
        if (error != null)
            return error;
        double fare = Double.parseDouble(f[4].trim());
        if (!f[5].equals("TRUE") && !f[5].equals("FALSE"))
            return "active must be TRUE or FALSE (found '" + f[5] + "')";
        if (!f[6].equals("TRUE") && !f[6].equals("FALSE"))
            return "checkedIn must be TRUE or FALSE (found '" + f[6] + "')";
        boolean active = f[5].equals("TRUE");
        boolean checkedIn = f[6].equals("TRUE");
        int checkInMinute = -1;
        if (f[7].length() > 0) {
            error = integerError(f[7], "checkInMinute", 0, 1439);
            if (error != null)
                return error;
            checkInMinute = Integer.parseInt(f[7].trim());
        }
        if (active) {
            if (Math.abs(fare - flight.calculateFare()) > 0.005)
                return "fare " + f[4] + " does not match the recalculated fare "
                        + Helper.money(flight.calculateFare());
            if (!seat.isFree())
                return "seat " + f[3] + " on " + f[2] + " is already taken by another ACTIVE booking";
            Booking[] onFlight = m.bookingsOfFlight(flight);
            for (int i = 0; i < onFlight.length; i++) {
                if (onFlight[i].isActive() && onFlight[i].getPassenger() == passenger)
                    return "passenger " + f[1] + " already has an ACTIVE booking on " + f[2];
            }
        }
        Booking booking = new Booking(id, passenger, flight, seat, fare, active, checkedIn, checkInMinute);
        if (!m.addBookingRecord(booking))
            return m.getLastError();
        if (active)
            seat.occupy(passenger.getPassengerId());
        return null;
    }

    private String loadBaggage(AirportManager m, String[] f) {
        if (f.length != 4)
            return countError(4, f.length);
        String id = f[0].trim();
        if (id.length() == 0)
            return "baggageId is empty";
        for (int i = 0; i < m.getBaggageCount(); i++) {
            if (m.getBaggage()[i].getBaggageId().equals(id))
                return "duplicate baggageId " + id;
        }
        Booking booking = m.findBooking(f[1]);
        if (booking == null)
            return "unknown bookingId " + f[1];
        String error = numberError(f[2], "weightKg");
        if (error != null)
            return error;
        double weight = Double.parseDouble(f[2].trim());
        if (weight > Baggage.MAX_KG)
            return "weight must be 0 to " + (int) Baggage.MAX_KG + " kg";
        error = numberError(f[3], "excessFee");
        if (error != null)
            return error;
        Baggage bag = new Baggage(id, booking, weight);
        double fee = Double.parseDouble(f[3].trim());
        if (Math.abs(fee - bag.getExcessFee()) > 0.005)
            return "excessFee " + f[3] + " does not match the recalculated fee " + Helper.money(bag.getExcessFee());
        if (booking.getBaggageCount() >= Booking.MAX_BAGS)
            return "booking " + f[1] + " already has " + Booking.MAX_BAGS + " bags";
        if (!m.addBaggageRecord(bag))
            return m.getLastError();
        booking.addBaggage(bag);
        return null;
    }
}
