public class Data {

    public static final int MAX_USERS = 10;
    public static final int MAX_BOOKINGS = 200;
    public static final int MAX_LOG = 300;
    public static final int OPEN_HOUR = 8;
    public static final int CLOSE_HOUR = 24;
    public static final int MAX_HOURS_PER_BOOKING = 4;
    public static final String[] COURT_NAMES = {"PS5", "Ping Pong", "Billiard"};

    public static int[] courtPrices = {250, 300, 300};
    public static int depositPercent = 20;
    public static int today;                           

    public static User[] users = new User[MAX_USERS];
    public static int userCount = 0;
    public static Booking[] bookings = new Booking[MAX_BOOKINGS];
    public static int bookingCount = 0;
    public static String[] logEntries = new String[MAX_LOG];
    public static int logCount = 0;

    // Adds one line to the audit log
    public static void audit(String actor, String event) {
        if (logCount < MAX_LOG) {
            logEntries[logCount] = Format.formatDate(today) + " | " + Format.pad(actor, 12) + " | " + event;
            logCount++;
        }
    }

    public static User findUser(String name) {
        for (int i = 0; i < userCount; i++) {
            if (users[i].getUsername().equals(name)) {
                return users[i];
            }
        }
        return null;                                      
    }

    public static boolean addBooking(Booking b) {
        if (bookingCount >= MAX_BOOKINGS) {
            return false;
        }
        bookings[bookingCount] = b;
        bookingCount++;
        return true;
    }

    
    public static int findBookingIndex(int id, int index) {
        if (index >= bookingCount) {
            return -1;                                   
        }
        if (bookings[index].getId() == id) {
            return index;                                 
        }
        return findBookingIndex(id, index + 1);           
    }

    public static boolean hasConflict(int court, int date, int start, int hours) {
        for (int i = 0; i < bookingCount; i++) {
            if (bookings[i].overlaps(court, date, start, hours)) {
                return true;
            }
        }
        return false;
    }

    public static int requiredDeposit(int total) {
        return (total * depositPercent + 99) / 100;       
    }
}