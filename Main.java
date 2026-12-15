public class Main {

    public static void main(String[] args) {
        System.out.println("==============================");
        System.out.println("   7K CLUB - BOOKING SYSTEM");
        System.out.println("==============================");

        Data.today = Input.readDate("Enter today's date:", 20250101, 21001231);

        Login.firstRunSetup();

        if (Input.readYesNo("Load 3 sample bookings for today")) {
            Data.addBooking(new Booking(0, "Ahmed Hassan", "+201001234567", Data.today, 10, 1, 250, 50));
            Data.addBooking(new Booking(1, "Mohamed Ali", "+201112233445", Data.today, 12, 1, 300, 300));
            Data.addBooking(new Booking(2, "Sara Khaled", "+201098765432", Data.today, 14, 1, 300, 60));
            Data.audit("system", "Sample bookings loaded");
            System.out.println("3 sample bookings loaded.");
        }

        boolean running = true;
        while (running) {
            User u = Login.loginScreen();
            if (u == null) {
                running = false;
            } else {
                runSession(u);
            }
        }
        System.out.println("Goodbye.");
    }

    
    static boolean isAllowed(String role, int choice) {
        switch (choice) {
            case 1: case 2: case 3: case 4: case 5: case 12:
                return true;                              // owner and staff
            case 6: case 7: case 8: case 9: case 10: case 11:
                return role.equals("OWNER");              // owner only
            default:
                return false;
        }
    }

    static void showMenu(User u) {
        String[] menu = {"", "View day schedule", "New booking", "List bookings for a day",
            "Search bookings by customer name", "Record a payment", "Cancel a booking",
            "Court statistics", "Revenue summary", "Venue settings (prices and deposit)",
            "Manage users", "View audit log", "Change my password"};
        System.out.println();
        System.out.println("----- MAIN MENU [" + u.getUsername() + " / " + u.getRole() + "] "
                           + Format.formatDate(Data.today) + " -----");
        for (int i = 1; i < menu.length; i++) {
            if (isAllowed(u.getRole(), i)) {
                System.out.println(i + ". " + menu[i]);
            }
        }
        System.out.println("0. Log out");
    }

    static void runSession(User u) {
        boolean loggedIn = true;
        int denied = 0;

        // new users must replace the temporary password first
        while (loggedIn && u.mustChangePassword()) {
            System.out.println();
            System.out.println("You must choose a new password before you can use the system.");
            if (!Login.changePassword(u)) {
                loggedIn = false;
            }
        }

        while (loggedIn) {
            showMenu(u);
            int choice = Input.readInt("Choose an option: ", 0, 12);

            if (choice != 0 && !isAllowed(u.getRole(), choice)) {
                System.out.println("Access denied: your account is not allowed to do that.");
                Data.audit(u.getUsername(), "ACCESS DENIED for option " + choice);
                denied++;
                if (denied >= 3) {
                    Data.audit(u.getUsername(), "LOGOUT after repeated denied actions");
                    System.out.println("Too many denied actions. You have been logged out.");
                    loggedIn = false;
                }
            } else {
                switch (choice) {
                    case 0:
                        Data.audit(u.getUsername(), "LOGOUT");
                        System.out.println("Logged out.");
                        loggedIn = false;
                        break;
                    case 1: Bookings.showSchedule(); break;
                    case 2: Bookings.newBooking(u); break;
                    case 3: Bookings.listBookings(u); break;
                    case 4: Bookings.searchBookings(u); break;
                    case 5: Bookings.recordPayment(u); break;
                    case 6: Bookings.cancelBooking(u); break;
                    case 7: Reports.courtStatistics(); break;
                    case 8: Reports.revenueSummary(); break;
                    case 9: Admin.venueSettings(u); break;
                    case 10: Admin.manageUsers(u); break;
                    case 11: Admin.viewAuditLog(); break;
                    case 12:
                        Login.changePassword(u);
                        if (u.isLocked()) {
                            loggedIn = false;
                        }
                        break;
                    default:
                        System.out.println("Unknown option.");
                }
            }
        }
    }
}