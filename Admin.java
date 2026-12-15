public class Admin {

    
    public static void venueSettings(User u) {
        int choice;
        do {
            System.out.println();
            System.out.println("--- Venue settings ---");
            for (int i = 0; i < Data.COURT_NAMES.length; i++) {
                System.out.println("  " + Data.COURT_NAMES[i] + " (" + Data.courtPrices[i] + " EGP/hour)");
            }
            System.out.println("  Minimum deposit: " + Data.depositPercent + "%");
            System.out.println("1. Change a court price   2. Change deposit percentage   0. Back");
            choice = Input.readInt("Choose: ", 0, 2);
            switch (choice) {
                case 1:
                    int c = Input.readInt("Court number: ", 1, Data.COURT_NAMES.length) - 1;
                    int price = Input.readInt("New price per hour (50-5000): ", 50, 5000);
                    Data.courtPrices[c] = price;
                    Data.audit(u.getUsername(), "PRICE " + Data.COURT_NAMES[c] + " set to " + price);
                    System.out.println("Price updated. (Existing bookings keep their old price.)");
                    break;
                case 2:
                    int percent = Input.readInt("New deposit percentage (0-100): ", 0, 100);
                    Data.depositPercent = percent;
                    Data.audit(u.getUsername(), "DEPOSIT set to " + percent + "%");
                    System.out.println("Deposit updated.");
                    break;
                default:
                    break;
            }
        } while (choice != 0);
    }

    
    public static void manageUsers(User u) {
        int choice;
        do {
            System.out.println();
            System.out.println("--- Manage users ---");
            System.out.println("1. List users   2. Add a user   3. Unlock a user   0. Back");
            choice = Input.readInt("Choose: ", 0, 3);
            switch (choice) {
                case 1:
                    for (int i = 0; i < Data.userCount; i++) {
                        System.out.println("  " + Data.users[i]);
                    }
                    break;
                case 2:
                    addUser(u);
                    break;
                case 3:
                    unlockUser(u);
                    break;
                default:
                    break;
            }
        } while (choice != 0);
    }

    static void addUser(User owner) {
        if (Data.userCount >= Data.MAX_USERS) {
            System.out.println("The user list is full (" + Data.MAX_USERS + " accounts).");
            return;
        }
        String username = Input.readUsername("New username: ");
        if (Data.findUser(username) != null) {
            System.out.println("That username is already used.");
            return;
        }
        System.out.println("  1. Staff (bookings and payments)   2. Owner (full access)");
        int roleChoice = Input.readInt("Role: ", 1, 2);
        String role = "STAFF";
        if (roleChoice == 2) {
            role = "OWNER";
        }
        System.out.println("Choose a TEMPORARY password. The new user must change it at first login.");
        String password = Login.readNewPassword(username, true);
        if (password == null) {
            System.out.println("No user was created.");
            return;
        }
        Data.users[Data.userCount] = new User(username, role, password, true);
        Data.userCount++;
        Data.audit(owner.getUsername(), "USER CREATED " + username + " (" + role + ")");
        System.out.println("User created.");
    }

    static void unlockUser(User owner) {
        String username = Input.readUsername("Username to unlock: ");
        User target = Data.findUser(username);
        if (target == null) {
            System.out.println("No such user.");
        } else if (!target.isLocked()) {
            System.out.println("That account is not locked.");
        } else {
            target.unlock();
            Data.audit(owner.getUsername(), "USER UNLOCKED " + target.getUsername());
            System.out.println("Account unlocked.");
        }
    }

    
    public static void viewAuditLog() {
        System.out.println();
        System.out.println("--- Audit log (oldest first) ---");
        for (int i = 0; i < Data.logCount; i++) {
            System.out.println(Data.logEntries[i]);
        }
    }
}