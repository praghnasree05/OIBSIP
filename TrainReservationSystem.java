import java.util.*;
import java.text.SimpleDateFormat;

// ─────────────────────────────────────────────────────────────────────────────
//  TRAIN RESERVATION SYSTEM — Single-file Java Program
//  Classes included:
//    1. User               – stores login credentials
//    2. Train              – stores train info
//    3. Passenger          – stores passenger details
//    4. Reservation        – a complete booking record
//    5. Database           – in-memory data store
//    6. AuthService        – handles login/logout
//    7. ReservationService – book & cancel tickets
//    8. PNRGenerator       – generates unique PNR numbers
//    9. InputValidator     – validates all user inputs
//   10. DisplayHelper      – formatted console output
//   11. LoginModule        – login UI flow
//   12. ReservationModule  – booking UI flow
//   13. CancellationModule – cancellation UI flow
//   14. DashboardModule    – view all bookings
//   15. TrainReservationSystem (main) – entry point & menu
// ─────────────────────────────────────────────────────────────────────────────

// ══════════════════════════════════════════════════════════════════════════════
// 1. User
// ══════════════════════════════════════════════════════════════════════════════
class User {
    private String loginId;
    private String password;
    private String fullName;
    private String role;

    public User(String loginId, String password, String fullName, String role) {
        this.loginId  = loginId;
        this.password = password;
        this.fullName = fullName;
        this.role     = role;
    }

    public String getLoginId()  { return loginId; }
    public String getPassword() { return password; }
    public String getFullName() { return fullName; }
    public String getRole()     { return role; }

    @Override
    public String toString() {
        return "User[" + loginId + " | " + fullName + " | " + role + "]";
    }
}

// ══════════════════════════════════════════════════════════════════════════════
// 2. Train
// ══════════════════════════════════════════════════════════════════════════════
class Train {
    private String trainNumber;
    private String trainName;
    private String sourceStation;
    private String destinationStation;
    private int totalSeats;
    private int availableSeats;

    public Train(String trainNumber, String trainName,
                 String sourceStation, String destinationStation, int totalSeats) {
        this.trainNumber       = trainNumber;
        this.trainName         = trainName;
        this.sourceStation     = sourceStation;
        this.destinationStation = destinationStation;
        this.totalSeats        = totalSeats;
        this.availableSeats    = totalSeats;
    }

    public String getTrainNumber()       { return trainNumber; }
    public String getTrainName()         { return trainName; }
    public String getSourceStation()     { return sourceStation; }
    public String getDestinationStation(){ return destinationStation; }
    public int    getTotalSeats()        { return totalSeats; }
    public int    getAvailableSeats()    { return availableSeats; }

    public boolean bookSeat()   { if (availableSeats > 0) { availableSeats--; return true; } return false; }
    public void    cancelSeat() { if (availableSeats < totalSeats) availableSeats++; }

    @Override
    public String toString() {
        return String.format("%-8s | %-30s | %-20s -> %-20s | Seats: %d",
            trainNumber, trainName, sourceStation, destinationStation, availableSeats);
    }
}

// ══════════════════════════════════════════════════════════════════════════════
// 3. Passenger
// ══════════════════════════════════════════════════════════════════════════════
class Passenger {
    private String name;
    private int    age;
    private String gender;
    private String contactNumber;

    public Passenger(String name, int age, String gender, String contactNumber) {
        this.name          = name;
        this.age           = age;
        this.gender        = gender;
        this.contactNumber = contactNumber;
    }

    public String getName()          { return name; }
    public int    getAge()           { return age; }
    public String getGender()        { return gender; }
    public String getContactNumber() { return contactNumber; }

    @Override
    public String toString() {
        return name + " | Age: " + age + " | " + gender + " | Contact: " + contactNumber;
    }
}

// ══════════════════════════════════════════════════════════════════════════════
// 4. Reservation
// ══════════════════════════════════════════════════════════════════════════════
class Reservation {
    public enum Status { CONFIRMED, CANCELLED, WAITING }

    private String     pnrNumber;
    private Passenger  passenger;
    private Train      train;
    private String     classType;
    private String     journeyDate;
    private String     boardingStation;
    private String     destinationStation;
    private Status     status;
    private String     bookedAt;
    private String     bookedByUser;

    public Reservation(String pnrNumber, Passenger passenger, Train train,
                       String classType, String journeyDate,
                       String boardingStation, String destinationStation,
                       String bookedByUser) {
        this.pnrNumber          = pnrNumber;
        this.passenger          = passenger;
        this.train              = train;
        this.classType          = classType;
        this.journeyDate        = journeyDate;
        this.boardingStation    = boardingStation;
        this.destinationStation = destinationStation;
        this.status             = Status.CONFIRMED;
        this.bookedAt           = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date());
        this.bookedByUser       = bookedByUser;
    }

    public String    getPnrNumber()          { return pnrNumber; }
    public Passenger getPassenger()          { return passenger; }
    public Train     getTrain()              { return train; }
    public String    getClassType()          { return classType; }
    public String    getJourneyDate()        { return journeyDate; }
    public String    getBoardingStation()    { return boardingStation; }
    public String    getDestinationStation() { return destinationStation; }
    public Status    getStatus()             { return status; }
    public String    getBookedAt()           { return bookedAt; }
    public String    getBookedByUser()       { return bookedByUser; }

    public void cancel() { this.status = Status.CANCELLED; }

    public void printTicket() {
        System.out.println();
        DisplayHelper.printBorder('═', 70);
        System.out.println("               🎫  TRAIN TICKET / RESERVATION SLIP");
        DisplayHelper.printBorder('─', 70);
        System.out.printf("  PNR Number    : %-20s  Status  : %s%n", pnrNumber, status);
        System.out.printf("  Booked At     : %-20s  By User : %s%n", bookedAt, bookedByUser);
        DisplayHelper.printBorder('─', 70);
        System.out.printf("  Passenger     : %-30s%n", passenger.getName());
        System.out.printf("  Age / Gender  : %d / %-25s%n", passenger.getAge(), passenger.getGender());
        System.out.printf("  Contact       : %-30s%n", passenger.getContactNumber());
        DisplayHelper.printBorder('─', 70);
        System.out.printf("  Train No.     : %-10s  Train Name : %s%n",
            train.getTrainNumber(), train.getTrainName());
        System.out.printf("  Class         : %-30s%n", classType);
        System.out.printf("  Journey Date  : %-30s%n", journeyDate);
        System.out.printf("  From          : %-30s%n", boardingStation);
        System.out.printf("  To            : %-30s%n", destinationStation);
        DisplayHelper.printBorder('═', 70);
        System.out.println();
    }
}

// ══════════════════════════════════════════════════════════════════════════════
// 5. Database  (in-memory)
// ══════════════════════════════════════════════════════════════════════════════
class Database {
    private static final Map<String, User>        users        = new LinkedHashMap<>();
    private static final Map<String, Train>       trains       = new LinkedHashMap<>();
    private static final Map<String, Reservation> reservations = new LinkedHashMap<>();

    static {
        // Seed users
        users.put("admin",  new User("admin",  "admin123",  "System Administrator", "ADMIN"));
        users.put("user1",  new User("user1",  "pass123",   "Rajesh Kumar",         "USER"));
        users.put("user2",  new User("user2",  "pass456",   "Priya Sharma",         "USER"));

        // Seed trains
        trains.put("12301", new Train("12301", "Howrah Rajdhani Express",     "Howrah",         "New Delhi",       500));
        trains.put("12302", new Train("12302", "New Delhi Rajdhani Express",  "New Delhi",      "Howrah",          500));
        trains.put("12951", new Train("12951", "Mumbai Rajdhani Express",     "Mumbai Central", "New Delhi",       450));
        trains.put("12621", new Train("12621", "Tamil Nadu Express",          "Chennai Central","New Delhi",       600));
        trains.put("22691", new Train("22691", "Bangalore Rajdhani Express",  "Bangalore",      "Hazrat Nizamuddin",380));
        trains.put("12001", new Train("12001", "Bhopal Shatabdi Express",     "New Delhi",      "Bhopal",          300));
        trains.put("11301", new Train("11301", "Udyan Express",               "Mumbai CST",     "Bangalore",       550));
        trains.put("12259", new Train("12259", "Sealdah Duronto Express",     "Sealdah",        "New Delhi",       420));
    }

    // ── User ops ──
    public static User        getUser(String id)         { return users.get(id); }
    public static Collection<User> getAllUsers()          { return users.values(); }

    // ── Train ops ──
    public static Train        getTrain(String num)       { return trains.get(num); }
    public static Collection<Train> getAllTrains()        { return trains.values(); }

    // ── Reservation ops ──
    public static void             addReservation(Reservation r) { reservations.put(r.getPnrNumber(), r); }
    public static Reservation      getReservation(String pnr)   { return reservations.get(pnr); }
    public static Collection<Reservation> getAllReservations()   { return reservations.values(); }
    public static boolean          hasPNR(String pnr)            { return reservations.containsKey(pnr); }
}

// ══════════════════════════════════════════════════════════════════════════════
// 6. AuthService
// ══════════════════════════════════════════════════════════════════════════════
class AuthService {
    private User currentUser = null;

    public boolean login(String loginId, String password) {
        User u = Database.getUser(loginId);
        if (u != null && u.getPassword().equals(password)) {
            currentUser = u;
            return true;
        }
        return false;
    }

    public void    logout()         { currentUser = null; }
    public boolean isLoggedIn()     { return currentUser != null; }
    public User    getCurrentUser() { return currentUser; }
}

// ══════════════════════════════════════════════════════════════════════════════
// 7. ReservationService
// ══════════════════════════════════════════════════════════════════════════════
class ReservationService {

    public Reservation bookTicket(Passenger passenger, String trainNumber,
                                   String classType, String journeyDate,
                                   String from, String to, String bookedBy) {
        Train train = Database.getTrain(trainNumber);
        if (train == null)           throw new IllegalArgumentException("Train not found: " + trainNumber);
        if (!train.bookSeat())       throw new IllegalStateException("No seats available on this train.");

        String     pnr = PNRGenerator.generate();
        Reservation r  = new Reservation(pnr, passenger, train, classType,
                                          journeyDate, from, to, bookedBy);
        Database.addReservation(r);
        return r;
    }

    public Reservation cancelTicket(String pnr) {
        Reservation r = Database.getReservation(pnr);
        if (r == null)                              throw new IllegalArgumentException("PNR not found: " + pnr);
        if (r.getStatus() == Reservation.Status.CANCELLED)
            throw new IllegalStateException("Ticket is already cancelled.");
        r.cancel();
        r.getTrain().cancelSeat();
        return r;
    }
}

// ══════════════════════════════════════════════════════════════════════════════
// 8. PNRGenerator
// ══════════════════════════════════════════════════════════════════════════════
class PNRGenerator {
    private static final Random RNG = new Random();

    public static String generate() {
        String pnr;
        do {
            pnr = String.valueOf(2_000_000_000L + (long)(RNG.nextInt(900_000_000)));
        } while (Database.hasPNR(pnr));
        return pnr;
    }
}

// ══════════════════════════════════════════════════════════════════════════════
// 9. InputValidator
// ══════════════════════════════════════════════════════════════════════════════
class InputValidator {

    public static boolean isValidName(String name) {
        return name != null && name.trim().length() >= 2 && name.trim().matches("[a-zA-Z .]+");
    }

    public static boolean isValidAge(int age) {
        return age >= 1 && age <= 120;
    }

    public static boolean isValidGender(String g) {
        return g.equalsIgnoreCase("Male") || g.equalsIgnoreCase("Female") || g.equalsIgnoreCase("Other");
    }

    public static boolean isValidContact(String c) {
        return c != null && c.trim().matches("\\d{10}");
    }

    public static boolean isValidDate(String date) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            sdf.setLenient(false);
            sdf.parse(date);
            return true;
        } catch (Exception e) { return false; }
    }

    public static boolean isValidClass(String cls) {
        String[] valid = {"1","2","3","4","5"};
        for (String v : valid) if (v.equals(cls)) return true;
        return false;
    }
}

// ══════════════════════════════════════════════════════════════════════════════
// 10. DisplayHelper
// ══════════════════════════════════════════════════════════════════════════════
class DisplayHelper {

    public static void printBorder(char ch, int len) {
        System.out.println(String.valueOf(ch).repeat(len));
    }

    public static void printHeader(String title) {
        System.out.println();
        printBorder('═', 70);
        int pad = (70 - title.length()) / 2;
        System.out.println(" ".repeat(Math.max(pad,0)) + title);
        printBorder('═', 70);
    }

    public static void printSuccess(String msg) { System.out.println("\n  ✔  " + msg); }
    public static void printError  (String msg) { System.out.println("\n  ✘  ERROR: " + msg); }
    public static void printInfo   (String msg) { System.out.println("  ℹ  " + msg); }

    public static void printClassMenu() {
        System.out.println("     1. Sleeper (SL)");
        System.out.println("     2. AC 3 Tier (3A)");
        System.out.println("     3. AC 2 Tier (2A)");
        System.out.println("     4. AC First Class (1A)");
        System.out.println("     5. General (GEN)");
    }

    public static String resolveClass(String choice) {
        switch(choice) {
            case "1": return "Sleeper (SL)";
            case "2": return "AC 3 Tier (3A)";
            case "3": return "AC 2 Tier (2A)";
            case "4": return "AC First Class (1A)";
            case "5": return "General (GEN)";
            default:  return "Unknown";
        }
    }

    public static void printAllTrains() {
        System.out.println();
        printBorder('─', 100);
        System.out.printf("  %-8s | %-30s | %-20s -> %-20s | %s%n",
            "Train No","Train Name","From","To","Avail.Seats");
        printBorder('─', 100);
        for (Train t : Database.getAllTrains()) {
            System.out.printf("  %s%n", t);
        }
        printBorder('─', 100);
    }
}

// ══════════════════════════════════════════════════════════════════════════════
// 11. LoginModule
// ══════════════════════════════════════════════════════════════════════════════
class LoginModule {
    private final AuthService    auth;
    private final Scanner        sc;

    public LoginModule(AuthService auth, Scanner sc) {
        this.auth = auth;
        this.sc   = sc;
    }

    public boolean run() {
        DisplayHelper.printHeader("🔐  LOGIN — TRAIN RESERVATION SYSTEM");
        System.out.print("  Enter Login ID   : ");
        String id = sc.nextLine().trim();
        System.out.print("  Enter Password   : ");
        String pw = sc.nextLine().trim();

        if (auth.login(id, pw)) {
            DisplayHelper.printSuccess("Welcome, " + auth.getCurrentUser().getFullName()
                + "! [" + auth.getCurrentUser().getRole() + "]");
            return true;
        } else {
            DisplayHelper.printError("Invalid credentials. Please try again.");
            return false;
        }
    }
}

// ══════════════════════════════════════════════════════════════════════════════
// 12. ReservationModule
// ══════════════════════════════════════════════════════════════════════════════
class ReservationModule {
    private final ReservationService svc;
    private final AuthService        auth;
    private final Scanner            sc;

    public ReservationModule(ReservationService svc, AuthService auth, Scanner sc) {
        this.svc  = svc;
        this.auth = auth;
        this.sc   = sc;
    }

    public void run() {
        DisplayHelper.printHeader("🎫  BOOK TRAIN TICKET");

        // ── Show available trains ──
        System.out.println("\n  Available Trains:");
        DisplayHelper.printAllTrains();

        // ── Passenger details ──
        System.out.println("\n  ── Passenger Details ──────────────────────────");

        String name;
        while (true) {
            System.out.print("  Full Name        : ");
            name = sc.nextLine().trim();
            if (InputValidator.isValidName(name)) break;
            DisplayHelper.printError("Name must be at least 2 characters and contain only letters/spaces.");
        }

        int age;
        while (true) {
            System.out.print("  Age              : ");
            try {
                age = Integer.parseInt(sc.nextLine().trim());
                if (InputValidator.isValidAge(age)) break;
            } catch (NumberFormatException ignored) {}
            DisplayHelper.printError("Enter a valid age between 1 and 120.");
        }

        String gender;
        while (true) {
            System.out.print("  Gender (Male/Female/Other): ");
            gender = sc.nextLine().trim();
            if (InputValidator.isValidGender(gender)) break;
            DisplayHelper.printError("Enter Male, Female, or Other.");
        }

        String contact;
        while (true) {
            System.out.print("  Contact (10 digits): ");
            contact = sc.nextLine().trim();
            if (InputValidator.isValidContact(contact)) break;
            DisplayHelper.printError("Contact must be exactly 10 digits.");
        }

        // ── Journey details ──
        System.out.println("\n  ── Journey Details ─────────────────────────────");

        String trainNo;
        Train train;
        while (true) {
            System.out.print("  Train Number     : ");
            trainNo = sc.nextLine().trim();
            train   = Database.getTrain(trainNo);
            if (train != null) break;
            DisplayHelper.printError("Train number not found. Check available trains above.");
        }

        System.out.println("  Train Name       : " + train.getTrainName() + "  (auto-filled)");

        System.out.println("  Select Class Type:");
        DisplayHelper.printClassMenu();
        String classChoice;
        while (true) {
            System.out.print("  Enter choice (1-5): ");
            classChoice = sc.nextLine().trim();
            if (InputValidator.isValidClass(classChoice)) break;
            DisplayHelper.printError("Please enter a number between 1 and 5.");
        }
        String classType = DisplayHelper.resolveClass(classChoice);

        String journeyDate;
        while (true) {
            System.out.print("  Journey Date (dd/MM/yyyy): ");
            journeyDate = sc.nextLine().trim();
            if (InputValidator.isValidDate(journeyDate)) break;
            DisplayHelper.printError("Enter a valid date in dd/MM/yyyy format.");
        }

        String from;
        while (true) {
            System.out.print("  Boarding Station [" + train.getSourceStation() + "]: ");
            from = sc.nextLine().trim();
            if (from.isEmpty()) from = train.getSourceStation();
            if (!from.isEmpty()) break;
        }

        String to;
        while (true) {
            System.out.print("  Destination Stn  [" + train.getDestinationStation() + "]: ");
            to = sc.nextLine().trim();
            if (to.isEmpty()) to = train.getDestinationStation();
            if (!to.isEmpty() && !to.equalsIgnoreCase(from)) break;
            DisplayHelper.printError("Destination cannot be empty or same as boarding station.");
        }

        // ── Confirm & Book ──
        System.out.println("\n  ── Confirm Booking ─────────────────────────────");
        System.out.println("  Passenger : " + name + " | Age: " + age + " | " + gender);
        System.out.println("  Train     : " + trainNo + " — " + train.getTrainName());
        System.out.println("  Class     : " + classType);
        System.out.println("  Date      : " + journeyDate);
        System.out.println("  Route     : " + from + "  →  " + to);
        System.out.print("\n  Confirm booking? (yes/no): ");
        if (!sc.nextLine().trim().equalsIgnoreCase("yes")) {
            DisplayHelper.printInfo("Booking cancelled by user.");
            return;
        }

        try {
            Passenger  p   = new Passenger(name, age, gender, contact);
            Reservation res = svc.bookTicket(p, trainNo, classType, journeyDate, from, to,
                                              auth.getCurrentUser().getLoginId());
            DisplayHelper.printSuccess("Ticket booked successfully!");
            res.printTicket();
        } catch (Exception e) {
            DisplayHelper.printError(e.getMessage());
        }
    }
}

// ══════════════════════════════════════════════════════════════════════════════
// 13. CancellationModule
// ══════════════════════════════════════════════════════════════════════════════
class CancellationModule {
    private final ReservationService svc;
    private final Scanner            sc;

    public CancellationModule(ReservationService svc, Scanner sc) {
        this.svc = svc;
        this.sc  = sc;
    }

    public void run() {
        DisplayHelper.printHeader("✕  CANCEL TRAIN TICKET");

        System.out.print("  Enter PNR Number : ");
        String pnr = sc.nextLine().trim();

        Reservation r = Database.getReservation(pnr);
        if (r == null) {
            DisplayHelper.printError("No reservation found for PNR: " + pnr);
            return;
        }
        if (r.getStatus() == Reservation.Status.CANCELLED) {
            DisplayHelper.printError("This ticket is already cancelled.");
            return;
        }

        System.out.println("\n  ── Reservation Details ─────────────────────────");
        r.printTicket();

        System.out.print("  Confirm cancellation? (yes/no): ");
        if (!sc.nextLine().trim().equalsIgnoreCase("yes")) {
            DisplayHelper.printInfo("Cancellation aborted. Ticket remains active.");
            return;
        }

        try {
            svc.cancelTicket(pnr);
            DisplayHelper.printSuccess("Ticket PNR " + pnr + " has been successfully CANCELLED.");
        } catch (Exception e) {
            DisplayHelper.printError(e.getMessage());
        }
    }
}

// ══════════════════════════════════════════════════════════════════════════════
// 14. DashboardModule
// ══════════════════════════════════════════════════════════════════════════════
class DashboardModule {
    private final AuthService auth;
    private final Scanner     sc;

    public DashboardModule(AuthService auth, Scanner sc) {
        this.auth = auth;
        this.sc   = sc;
    }

    public void showDashboard() {
        DisplayHelper.printHeader("📊  DASHBOARD — ALL RESERVATIONS");

        Collection<Reservation> all = Database.getAllReservations();
        if (all.isEmpty()) {
            DisplayHelper.printInfo("No reservations found.");
            return;
        }

        long confirmed = all.stream().filter(r -> r.getStatus() == Reservation.Status.CONFIRMED).count();
        long cancelled = all.stream().filter(r -> r.getStatus() == Reservation.Status.CANCELLED).count();

        System.out.println();
        System.out.printf("  Total Bookings : %-5d  |  Confirmed : %-5d  |  Cancelled : %d%n",
            all.size(), confirmed, cancelled);
        System.out.println();

        System.out.printf("  %-12s | %-20s | %-8s | %-25s | %-12s | %s%n",
            "PNR","Passenger","Train","Train Name","Date","Status");
        DisplayHelper.printBorder('─', 100);

        for (Reservation r : all) {
            System.out.printf("  %-12s | %-20s | %-8s | %-25s | %-12s | %s%n",
                r.getPnrNumber(),
                r.getPassenger().getName(),
                r.getTrain().getTrainNumber(),
                r.getTrain().getTrainName(),
                r.getJourneyDate(),
                r.getStatus()
            );
        }
        DisplayHelper.printBorder('─', 100);
    }

    public void searchByPNR() {
        DisplayHelper.printHeader("🔍  SEARCH RESERVATION BY PNR");
        System.out.print("  Enter PNR Number : ");
        String pnr = sc.nextLine().trim();
        Reservation r = Database.getReservation(pnr);
        if (r == null) { DisplayHelper.printError("No reservation found for PNR: " + pnr); return; }
        r.printTicket();
    }

    public void showTrainStatus() {
        DisplayHelper.printHeader("🚂  TRAIN AVAILABILITY STATUS");
        DisplayHelper.printAllTrains();
    }
}

// ══════════════════════════════════════════════════════════════════════════════
// 15. TrainReservationSystem  (MAIN CLASS)
// ══════════════════════════════════════════════════════════════════════════════
public class TrainReservationSystem {

    private static final Scanner            sc   = new Scanner(System.in);
    private static final AuthService        auth = new AuthService();
    private static final ReservationService svc  = new ReservationService();

    public static void main(String[] args) {
        displayWelcomeBanner();

        // ── Login loop ──
        LoginModule loginModule = new LoginModule(auth, sc);
        int attempts = 0;
        while (!auth.isLoggedIn()) {
            if (attempts >= 3) {
                DisplayHelper.printError("Too many failed attempts. Exiting.");
                System.exit(1);
            }
            loginModule.run();
            attempts++;
        }

        // ── Main menu ──
        mainMenu();

        System.out.println("\n  Thank you for using RailBook. Safe travels! 🚂");
        sc.close();
    }

    private static void mainMenu() {
        ReservationModule  resMod  = new ReservationModule(svc, auth, sc);
        CancellationModule canMod  = new CancellationModule(svc, sc);
        DashboardModule    dashMod = new DashboardModule(auth, sc);

        boolean running = true;
        while (running) {
            DisplayHelper.printHeader("🚂  RAILBOOK — MAIN MENU  |  User: "
                + auth.getCurrentUser().getFullName());
            System.out.println("     1.  Book a Train Ticket");
            System.out.println("     2.  Cancel a Ticket");
            System.out.println("     3.  View All Reservations");
            System.out.println("     4.  Search Reservation by PNR");
            System.out.println("     5.  View Train Availability");
            System.out.println("     6.  Logout");
            System.out.println("     0.  Exit");
            DisplayHelper.printBorder('─', 70);
            System.out.print("  Enter choice : ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1": resMod.run();              break;
                case "2": canMod.run();              break;
                case "3": dashMod.showDashboard();   break;
                case "4": dashMod.searchByPNR();     break;
                case "5": dashMod.showTrainStatus(); break;
                case "6":
                    auth.logout();
                    DisplayHelper.printSuccess("Logged out successfully.");
                    // Re-login
                    LoginModule lm = new LoginModule(auth, sc);
                    int att = 0;
                    while (!auth.isLoggedIn() && att < 3) { lm.run(); att++; }
                    if (!auth.isLoggedIn()) running = false;
                    else resMod = new ReservationModule(svc, auth, sc);
                    break;
                case "0":
                    running = false; break;
                default:
                    DisplayHelper.printError("Invalid option. Please choose 0–6.");
            }

            if (running && !choice.equals("6") && !choice.equals("0")) {
                System.out.print("\n  Press ENTER to return to menu...");
                sc.nextLine();
            }
        }
    }

    private static void displayWelcomeBanner() {
        System.out.println();
        DisplayHelper.printBorder('═', 70);
        System.out.println("                                                    ");
        System.out.println("        ██████╗  █████╗ ██╗██╗     ██████╗  ██████╗  ██████╗ ██╗  ██╗");
        System.out.println("        ██╔══██╗██╔══██╗██║██║     ██╔══██╗██╔═══██╗██╔═══██╗██║ ██╔╝");
        System.out.println("        ██████╔╝███████║██║██║     ██████╔╝██║   ██║██║   ██║█████╔╝ ");
        System.out.println("        ██╔══██╗██╔══██║██║██║     ██╔══██╗██║   ██║██║   ██║██╔═██╗ ");
        System.out.println("        ██║  ██║██║  ██║██║███████╗██████╔╝╚██████╔╝╚██████╔╝██║  ██╗");
        System.out.println("        ╚═╝  ╚═╝╚═╝  ╚═╝╚═╝╚══════╝╚═════╝  ╚═════╝  ╚═════╝ ╚═╝  ╚═╝");
        System.out.println();
        System.out.println("               🚂  Online Train Reservation System  🚂");
        System.out.println("               ─────────────────────────────────────");
        System.out.println("               Demo Logins:  admin/admin123  |  user1/pass123");
        DisplayHelper.printBorder('═', 70);
        System.out.println();
    }
}