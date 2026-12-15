public class Login {

    
    public static boolean canLock(User u) {
        if (!u.getRole().equals("OWNER")) {
            return true;
        }
        for (int i = 0; i < Data.userCount; i++) {
            User other = Data.users[i];
            if (other != u && !other.isLocked() && other.getRole().equals("OWNER")) {
                return true;
            }
        }
        return false;
    }

    public static String readNewPassword(String username, boolean allowCancel) {
        System.out.println("Password rules: 8-64 characters, at least one digit,");
        System.out.println("one uppercase letter, one lowercase letter, not the same as the username.");
        while (true) {
            String label = "New password: ";
            if (allowCancel) {
                label = "New password (empty to cancel): ";
            }
            String pw = Input.readLine(label);
            if (allowCancel && pw.length() == 0) {
                return null;
            }
            String problem = Validate.passwordProblem(pw, username);
            if (problem.length() > 0) {
                System.out.println(problem);
            } else {
                String again = Input.readLine("Type it again to confirm: ");
                if (pw.equals(again)) {
                    return pw;
                }
                System.out.println("The two passwords do not match.");
            }
        }
    }

    public static void firstRunSetup() {
        System.out.println();
        System.out.println("First-time setup: create the OWNER account.");
        String username = Input.readUsername("Owner username: ");
        String password = readNewPassword(username, false);
        Data.users[Data.userCount] = new User(username, "OWNER", password, false);
        Data.userCount++;
        Data.audit("system", "Owner account created: " + username);
        System.out.println("Owner account created.");
    }

    
    public static User loginScreen() {
        int attempts = 0;
        while (attempts < 5) {
            System.out.println();
            System.out.println("=== LOGIN ===");
            String name = Input.readLine("Username (0 to exit): ");
            if (name.equals("0")) {
                return null;
            }
            String password = Input.readLine("Password: ");

            User u = Data.findUser(name);
            if (u != null && !u.isLocked()) {
                if (u.checkPassword(password)) {
                    u.resetFailures();
                    Data.audit(name, "LOGIN OK");
                    System.out.println("Welcome, " + name + " (" + u.getRole() + ").");
                    return u;
                }
                boolean nowLocked = u.registerFailure(canLock(u));
                Data.audit(name, "LOGIN FAILED (attempt " + u.getFailedAttempts() + ")");
                if (nowLocked) {
                    Data.audit(name, "ACCOUNT LOCKED");
                }
            } else if (u != null) {
                Data.audit(name, "LOGIN REFUSED (account locked)");
            } else {
                Data.audit("-", "LOGIN FAILED (unknown username)");
            }
            attempts++;
            // Same message for every failure: never tell an attacker which part was wrong
            System.out.println("Invalid username or password, or the account is locked.");
            System.out.println("If you need help, ask the owner.");
        }
        Data.audit("-", "Login screen closed after too many failures");
        System.out.println("Too many failed attempts. The program will close for safety.");
        return null;
    }

    
    public static boolean changePassword(User u) {
        String current = Input.readLine("Current password (empty to cancel): ");
        if (current.length() == 0) {
            return false;
        }
        if (!u.checkPassword(current)) {
            boolean nowLocked = u.registerFailure(canLock(u));
            Data.audit(u.getUsername(), "PASSWORD CHANGE FAILED (wrong current password)");
            if (nowLocked) {
                Data.audit(u.getUsername(), "ACCOUNT LOCKED");
                System.out.println("Too many failed attempts. This account is now locked.");
            } else {
                System.out.println("The current password is not correct.");
            }
            return false;
        }
        u.resetFailures();
        String newPassword = readNewPassword(u.getUsername(), true);
        if (newPassword == null) {
            return false;
        }
        if (u.checkPassword(newPassword)) {
            System.out.println("The new password must be different from the old one.");
            return false;
        }
        u.setPassword(newPassword);
        Data.audit(u.getUsername(), "PASSWORD CHANGED");
        System.out.println("Password changed.");
        return true;
    }
}