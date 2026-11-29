// Entry point and console menus (Figures 1, 2 and 11).
// Main menu: 1 Operator, 2 Passenger, 0 Save and exit.
public class AirportApp {

    public static final String STAFF_PIN = "0000";

    private AirportManager manager = new AirportManager(new Airport("Beirut Airport"));
    private Input in = new Input();
    private CsvManager csv = new CsvManager(in);

    public static void main(String[] args) {
        AirportApp app = new AirportApp();
        app.run();
    }

    private OperationalReport report() {
        return new OperationalReport(this.manager);
    }

    public void run() {
        System.out.println("Airport Management System");
        if (!this.csv.loadAll(this.manager)) {
            System.out.println("Startup stopped.");
            return;
        }
        mainMenu();
    }

    // ---- main menu and login (Figure 2) --------------------------------

    private void mainMenu() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("=== MAIN MENU ===");
            System.out.println("1. Operator");
            System.out.println("2. Passenger");
            System.out.println("0. Save and exit");
            int choice = this.in.integer("Choice", 0, 2);
            switch (choice) {
                case 1:
                    operatorLogin();
                    break;
                case 2:
                    passengerEntry();
                    break;
                case 0:
                    running = !exitFlow();
                    break;
            }
        }
        System.out.println("Program ends.");
    }

    // Figure 11. Returns true when the program should end
    private boolean exitFlow() {
        if (!this.in.yesNo("Save data before exit?"))
            return true;
        if (this.csv.saveAll(this.manager))
            return true;
        System.out.println("Warning: data was NOT saved.");
        return this.in.yesNo("Exit anyway?");
    }

    private void operatorLogin() {
        for (int tries = 1; tries <= 3; tries++) {
            String pin = this.in.line("Staff PIN: ");
            if (pin.equals(STAFF_PIN)) {
                operatorMenu();
                return;
            }
            System.out.println("Error in PIN: wrong PIN (" + tries + "/3).");
        }
        System.out.println("Too many wrong PINs, back to the main menu.");
    }

    private void passengerEntry() {
        System.out.println("1. Log in");
        System.out.println("2. Register");
        System.out.println("0. Back");
        int choice = this.in.integer("Choice", 0, 2);
        if (choice == 1) {
            String id = this.in.line("Passenger ID: ");
            String passport = this.in.line("Passport number: ").toUpperCase();
            Passenger found = this.manager.findPassenger(id);
            if (found == null || !found.getPassportNo().equalsIgnoreCase(passport)) {
                System.out.println("Error in login: ID and passport do not match a saved passenger.");
            } else {
                System.out.println("Welcome, " + found.getFullName() + ".");
                passengerMenu(found);
            }
        } else if (choice == 2) {
            Passenger created = registerPassenger();
            if (created != null)
                passengerMenu(created);
        }
    }

    private Passenger registerPassenger() {
        String name = this.in.name("Full name");
        String passport = this.in.passport("Passport number");
        String email = this.in.email("Email");
        String phone = this.in.phone("Phone");
        Passenger p = this.manager.registerPassenger(name, passport, email, phone);
        if (p == null) {
            System.out.println("Error: could not register - " + this.manager.getLastError());
            return null;
        }
        System.out.println("Registered. Your passenger ID is " + p.getPassengerId()
                + " (keep it, you need it to log in).");
        return p;
    }

    // ---- operator menu -------------------------------------------------

    private void operatorMenu() {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println();
            System.out.println("=== OPERATOR MENU ===");
            System.out.println(" 1. Add flight             8. Add passenger");
            System.out.println(" 2. Change flight aircraft 9. Delete passenger");
            System.out.println(" 3. Change departure time 10. List bookings");
            System.out.println(" 4. Assign gate           11. Cancel a booking");
            System.out.println(" 5. Change flight status  12. Check-in");
            System.out.println(" 6. Add airline           13. Open/close counter");
            System.out.println(" 7. Add / delete aircraft 14. Reports");
            System.out.println("15. Search                16. Save     17. Load");
            System.out.println(" 0. Log out");
            int choice = this.in.integer("Choice", 0, 17);
            switch (choice) {
                case 1:
                    addFlight();
                    break;
                case 2:
                    changeAircraft();
                    break;
                case 3:
                    changeDeparture();
                    break;
                case 4:
                    assignGate();
                    break;
                case 5:
                    changeStatus();
                    break;
                case 6:
                    addAirline();
                    break;
                case 7:
                    aircraftMenu();
                    break;
                case 8:
                    registerPassenger();
                    break;
                case 9:
                    deletePassenger();
                    break;
                case 10:
                    listBookings();
                    break;
                case 11:
                    cancelBooking(null);
                    break;
                case 12:
                    checkIn();
                    break;
                case 13:
                    toggleCounter();
                    break;
                case 14:
                    reportsMenu();
                    break;
                case 15:
                    searchMenu();
                    break;
                case 16:
                    this.csv.saveAll(this.manager);
                    break;
                case 17:
                    loadData();
                    break;
                case 0:
                    loggedIn = false;
                    break;
            }
        }
    }

    private void listFleet() {
        System.out.println("Airlines: ");
        for (int i = 0; i < this.manager.getAirlineCount(); i++) {
            Airline a = this.manager.getAirlines()[i];
            System.out.println("  " + a.getAirlineId() + "  " + a.getName());
        }
        System.out.println("Aircraft:");
        for (int i = 0; i < this.manager.getAircraftCount(); i++) {
            Aircraft a = this.manager.getAircraft()[i];
            System.out.println("  " + a.getAircraftId() + "  " + a.getAirlineId() + "  " + a.getModel()
                    + "  seats " + a.getCapacity());
        }
    }

    private void addFlight() {
        listFleet();
        String airlineId = this.in.text("Airline ID");
        String aircraftId = this.in.text("Aircraft ID");
        String type = this.in.flightType("Type (DOMESTIC, INTERNATIONAL, CHARTER)");
        String destination = this.in.text("Destination");
        int departure = this.in.integer("Departure minute after midnight (30-1439)", 0, 100000);
        double price = this.in.decimal("Base price ($)", 0, 1000000);
        String gateId = this.in.optionalText("Gate ID");
        Flight f = this.manager.addFlight(type, airlineId, aircraftId, destination, departure, price, gateId);
        if (f == null) {
            System.out.println("Error: flight not created - " + this.manager.getLastError());
            return;
        }
        System.out.println("Flight " + f.getFlightId() + " created, departs " + Times.format(f.getDepartureMinute())
                + ", fare $" + Helper.money(f.calculateFare()) + ".");
    }

    private void changeAircraft() {
        String flightId = this.in.text("Flight ID");
        String aircraftId = this.in.text("New aircraft ID");
        if (this.manager.changeAircraft(flightId, aircraftId))
            System.out.println("Aircraft changed.");
        else
            System.out.println("Error: aircraft not changed - " + this.manager.getLastError());
    }

    private void changeDeparture() {
        String flightId = this.in.text("Flight ID");
        int minute = this.in.integer("New departure minute (30-1439)", 0, 100000);
        if (this.manager.changeDeparture(flightId, minute))
            System.out.println("Departure changed to " + Times.format(minute) + ".");
        else
            System.out.println("Error: departure not changed - " + this.manager.getLastError());
    }

    private void assignGate() {
        System.out.println("Gates:");
        for (int i = 0; i < this.manager.getGateCount(); i++) {
            Gate g = this.manager.getGates()[i];
            System.out.println("  " + g.getGateId() + "  " + g.getTerminalName() + "  " + g.getLabel());
        }
        String flightId = this.in.text("Flight ID");
        String gateId = this.in.text("Gate ID");
        if (this.manager.assignGate(flightId, gateId))
            System.out.println("Gate " + gateId + " assigned to " + flightId + ".");
        else
            System.out.println("Error: gate not assigned - " + this.manager.getLastError());
    }

    private void changeStatus() {
        String flightId = this.in.text("Flight ID");
        String next = this.in.flightStatus("New status (SCHEDULED, BOARDING, DEPARTED, CANCELLED)");
        if (this.manager.changeStatus(flightId, next))
            System.out.println("Flight " + flightId + " is now " + next + ".");
        else
            System.out.println("Error: status not changed - " + this.manager.getLastError());
    }

    private void addAirline() {
        Airline a = this.manager.addAirline(this.in.text("Airline name"));
        if (a == null)
            System.out.println("Error: airline not added - " + this.manager.getLastError());
        else
            System.out.println("Airline added with ID " + a.getAirlineId() + ".");
    }

    private void aircraftMenu() {
        System.out.println("1. Add passenger aircraft");
        System.out.println("2. Add cargo aircraft");
        System.out.println("3. Delete aircraft");
        System.out.println("0. Back");
        int choice = this.in.integer("Choice", 0, 3);
        if (choice == 1)
            addPassengerAircraft();
        else if (choice == 2)
            addCargoAircraft();
        else if (choice == 3)
            deleteAircraft();
    }

    private void addPassengerAircraft() {
        listFleet();
        String airlineId = this.in.text("Airline ID");
        String model = this.in.text("Model");
        int rows = this.in.integer("Rows (1-40)", -1000, 1000);
        int seats = this.in.integer("Seats per row (1-6)", -1000, 1000);
        Aircraft a = this.manager.addPassengerAircraft(airlineId, model, rows, seats);
        if (a == null)
            System.out.println("Error: aircraft not added - " + this.manager.getLastError());
        else
            System.out.println("Aircraft added with ID " + a.getAircraftId() + " (" + a.getCapacity() + " seats).");
    }

    private void addCargoAircraft() {
        listFleet();
        String airlineId = this.in.text("Airline ID");
        String model = this.in.text("Model");
        double kg = this.in.decimal("Cargo capacity (kg)", -1000000000, 1000000000);
        Aircraft a = this.manager.addCargoAircraft(airlineId, model, kg);
        if (a == null)
            System.out.println("Error: aircraft not added - " + this.manager.getLastError());
        else
            System.out.println("Cargo aircraft added with ID " + a.getAircraftId() + ".");
    }

    private void deleteAircraft() {
        listFleet();
        String id = this.in.text("Aircraft ID");
        if (this.manager.deleteAircraft(id))
            System.out.println("Aircraft deleted.");
        else
            System.out.println("Error: aircraft not deleted - " + this.manager.getLastError());
    }

    private void deletePassenger() {
        for (int i = 0; i < this.manager.getPassengerCount(); i++) {
            Passenger p = this.manager.getPassengers()[i];
            System.out.println("  " + p.getPassengerId() + "  " + p.getFullName());
        }
        String id = this.in.text("Passenger ID");
        if (this.manager.deletePassenger(id))
            System.out.println("Passenger deleted.");
        else
            System.out.println("Error: passenger not deleted - " + this.manager.getLastError());
    }

    private void listBookings() {
        if (this.manager.getBookingCount() == 0) {
            System.out.println("No bookings.");
            return;
        }
        for (int i = 0; i < this.manager.getBookingCount(); i++)
            System.out.println(describe(this.manager.getBookings()[i]));
    }

    private String describe(Booking b) {
        String state = "CANCELLED";
        if (b.isActive())
            state = "ACTIVE";
        String text = b.getBookingId() + "  " + b.getFlight().getFlightId() + " to " + b.getFlight().getDestination()
                + "  seat " + b.getSeat().getLabel() + "  " + b.getPassenger().getFullName()
                + "  $" + Helper.money(b.getFare()) + "  " + state;
        if (b.isCheckedIn())
            text += ", checked in";
        return text;
    }

    // requesterId null = staff
    private void cancelBooking(String requesterId) {
        String bookingId = this.in.text("Booking ID");
        if (this.manager.cancelBooking(bookingId, requesterId))
            System.out.println("Booking cancelled and the seat is free again.");
        else
            System.out.println("Error: not cancelled - " + this.manager.getLastError());
    }

    // ---- check-in (Figure 7) -------------------------------------------

    private void printCounters() {
        CheckInCounter[] counters = this.manager.getCounters();
        for (int i = 0; i < counters.length; i++) {
            String state = "closed";
            if (counters[i].isOpen())
                state = "OPEN";
            System.out.println("  " + counters[i].getCounterId() + "  " + state);
        }
    }

    private CheckInCounter findCounter(String id) {
        CheckInCounter[] counters = this.manager.getCounters();
        for (int i = 0; i < counters.length; i++) {
            if (counters[i].getCounterId().equals(id))
                return counters[i];
        }
        return null;
    }

    private void toggleCounter() {
        printCounters();
        String id = this.in.text("Counter ID");
        CheckInCounter counter = findCounter(id);
        if (counter == null) {
            System.out.println("Error: no counter '" + id + "'.");
            return;
        }
        if (counter.isOpen())
            counter.close();
        else
            counter.open();
        if (counter.isOpen())
            System.out.println("Counter " + id + " is now OPEN.");
        else
            System.out.println("Counter " + id + " is now closed.");
    }

    private void checkIn() {
        printCounters();
        String counterId = this.in.text("Counter ID");
        CheckInCounter counter = findCounter(counterId);
        if (counter == null) {
            System.out.println("Error: no counter '" + counterId + "'.");
            return;
        }
        String bookingId = this.in.text("Booking ID");
        Booking booking = this.manager.checkInPrecheck(bookingId, counter);
        if (booking == null) {
            System.out.println("Error: check-in rejected - " + this.manager.getLastError());
            return;
        }
        double[] weights = new double[Booking.MAX_BAGS];
        int bagCount = 0;
        boolean another = true;
        while (another) {
            weights[bagCount] = this.in.decimal("Weight of bag " + (bagCount + 1) + " (kg, 0-32)", 0, Baggage.MAX_KG);
            bagCount++;
            if (bagCount == Booking.MAX_BAGS) {
                System.out.println("That is the maximum of " + Booking.MAX_BAGS + " bags.");
                another = false;
            } else {
                another = this.in.yesNo("Another bag?");
            }
        }
        BoardingPass pass = this.manager.checkIn(booking, weights, bagCount, Times.now());
        if (pass == null) {
            System.out.println("Error: check-in rejected - " + this.manager.getLastError());
            return;
        }
        System.out.println("Check-in complete. Bag fees: $" + Helper.money(booking.getBaggageFees()));
        pass.print();
    }

    // ---- reports and search (Figures 8 and 9) --------------------------

    private Flight askFlight() {
        String id = this.in.text("Flight ID");
        Flight f = this.manager.findFlight(id);
        if (f == null)
            System.out.println("No flight found with ID '" + id + "'.");
        return f;
    }

    private void reportsMenu() {
        System.out.println("1. Departure board");
        System.out.println("2. Passenger manifest");
        System.out.println("3. Available seats");
        System.out.println("4. Occupancy percentage");
        System.out.println("5. Totals (active fares and bag fees)");
        System.out.println("0. Back");
        int choice = this.in.integer("Choice", 0, 5);
        if (choice == 1) {
            report().departureBoard();
        } else if (choice >= 2 && choice <= 5) {
            Flight f = askFlight();
            if (f != null) {
                if (choice == 2)
                    report().manifest(f);
                else if (choice == 3)
                    report().availableSeats(f);
                else if (choice == 4)
                    System.out.printf("Occupancy of %s: %.1f%%\n", f.getFlightId(), report().occupancy(f));
                else
                    report().printTotals(f);
            }
        }
    }

    private void searchMenu() {
        System.out.println("1. Find flight by ID");
        System.out.println("2. Find flights by destination (and earliest time)");
        System.out.println("3. Departure board from a time (binary search)");
        System.out.println("0. Back");
        int choice = this.in.integer("Choice", 0, 3);
        if (choice == 1) {
            Flight f = this.manager.findFlight(this.in.text("Flight ID"));
            if (f == null) {
                System.out.println("No flight found.");
            } else {
                Flight[] one = new Flight[1];
                one[0] = f;
                report().printBoard(one, 0);
            }
        } else if (choice == 2) {
            String destination = this.in.text("Destination");
            int earliest = this.in.integer("Earliest departure minute (0-1439)", 0, 1439);
            Flight[] found = this.manager.findFlight(destination, earliest);
            if (found.length == 0)
                System.out.println("No flight found.");
            else
                report().printBoard(found, 0);
        } else if (choice == 3) {
            int time = this.in.integer("From minute after midnight (0-1439)", 0, 1439);
            Flight[] sorted = this.manager.sortedSnapshot();
            int index = this.manager.firstIndexFrom(sorted, time);
            if (index < 0) {
                System.out.println("No flight found at or after " + Times.format(time) + ".");
            } else {
                System.out.println("First flight at or after " + Times.format(time) + " is at index " + index + ".");
                report().printBoard(sorted, index);
            }
        }
    }

    private void loadData() {
        if (!this.in.yesNo("Replace the current data with the saved files?"))
            return;
        AirportManager fresh = new AirportManager(new Airport("Beirut Airport"));
        if (this.csv.loadAll(fresh))
            this.manager = fresh;
        else
            System.out.println("Load cancelled, current data kept.");
    }

    // ---- passenger menu ------------------------------------------------

    private void passengerMenu(Passenger me) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println();
            System.out.println("=== PASSENGER MENU (" + me.getFullName() + ") ===");
            System.out.println("1. Departure board");
            System.out.println("2. Search");
            System.out.println("3. Free seats");
            System.out.println("4. Book a seat");
            System.out.println("5. My bookings");
            System.out.println("6. Cancel my booking");
            System.out.println("0. Log out");
            int choice = this.in.integer("Choice", 0, 6);
            switch (choice) {
                case 1:
                    report().departureBoard();
                    break;
                case 2:
                    searchMenu();
                    break;
                case 3:
                    showFreeSeats();
                    break;
                case 4:
                    bookSeat(me);
                    break;
                case 5:
                    showMyBookings(me);
                    break;
                case 6:
                    cancelBooking(me.getPassengerId());
                    break;
                case 0:
                    loggedIn = false;
                    break;
            }
        }
    }

    private void showFreeSeats() {
        Flight f = askFlight();
        if (f != null)
            report().availableSeats(f);
    }

    private void showMyBookings(Passenger me) {
        Booking[] mine = this.manager.bookingsOfPassenger(me.getPassengerId());
        if (mine.length == 0)
            System.out.println("You have no bookings.");
        for (int i = 0; i < mine.length; i++)
            System.out.println(describe(mine[i]));
    }

    private void bookSeat(Passenger me) {
        report().departureBoard();
        String flightId = this.in.text("Flight ID");
        Flight f = this.manager.findFlight(flightId);
        if (f != null)
            report().availableSeats(f);
        String label = this.in.text("Seat (e.g. 3B)").toUpperCase();
        Booking b = this.manager.bookSeat(me.getPassengerId(), flightId, label);
        if (b == null) {
            System.out.println("Error: booking rejected - " + this.manager.getLastError());
            return;
        }
        System.out.println("Booked " + b.getBookingId() + ": " + flightId + " seat " + label
                + ", fare $" + Helper.money(b.getFare()));
    }
}
