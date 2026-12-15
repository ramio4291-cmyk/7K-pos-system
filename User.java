public class User {

    private String username;
    private String role;             
    private long passwordHash;     
    private int failedAttempts;
    private boolean locked;
    private boolean mustChange;       

    public static final int MAX_FAILED = 3;

   
    public User(String username, String role, String password, boolean mustChange) {
        this.username = username;
        this.role = role;
        this.passwordHash = hashPassword(password);
        this.failedAttempts = 0;
        this.locked = false;
        this.mustChange = mustChange;
    }

   
    public static long hashPassword(String pw) {
        long h = 7;
        for (int round = 0; round < 1000; round++) {
            for (int i = 0; i < pw.length(); i++) {
                h = (h * 31 + pw.charAt(i) + round) % 1000000007L;
            }
        }
        return h;
    }

   
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public boolean isLocked() { return locked; }
    public boolean mustChangePassword() { return mustChange; }
    public int getFailedAttempts() { return failedAttempts; }

    
    public boolean checkPassword(String password) {
        return hashPassword(password) == passwordHash;
    }

    
    public boolean registerFailure(boolean canLock) {
        failedAttempts++;
        if (canLock && failedAttempts >= MAX_FAILED && !locked) {
            locked = true;
            return true;
        }
        return false;
    }

    public void resetFailures() {
        failedAttempts = 0;
    }

    public void unlock() {
        locked = false;
        failedAttempts = 0;
    }

    public void setPassword(String newPassword) {
        passwordHash = hashPassword(newPassword);
        mustChange = false;
    }

    public String toString() {
        String state = "active";
        if (locked) {
            state = "LOCKED";
        }
        return username + " (" + role + ") " + state;
    }
}