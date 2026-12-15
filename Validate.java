public class Validate {

    public static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    public static boolean isUpper(char c) {
        return c >= 'A' && c <= 'Z';
    }

    public static boolean isLower(char c) {
        return c >= 'a' && c <= 'z';
    }

    public static boolean isEnglishLetter(char c) {
        return isUpper(c) || isLower(c);
    }

    
    public static boolean isLetter(char c) {
        return isEnglishLetter(c) || (c >= 1569 && c <= 1610);
    }

    // RECURSION: true if every character is a digit
    public static boolean allDigits(String s) {
        if (s.length() == 0) {                            
            return true;
        }
        if (!isDigit(s.charAt(0))) {                      
            return false;
        }
        return allDigits(s.substring(1));                 
    }

    public static boolean isValidName(String s) {
        if (s.length() < 2 || s.length() > 40) {
            return false;
        }
        if (!isLetter(s.charAt(0))) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            boolean ok = isLetter(c) || c == ' ' || c == '-' || c == '\'' || c == '.';
            if (!ok) {
                return false;
            }
        }
        return true;
    }

    public static boolean isValidPhone(String s) {
        if (s.length() < 8 || s.length() > 16) {
            return false;
        }
        String digits = s;
        if (s.charAt(0) == '+') {
            digits = s.substring(1);
        }
        if (digits.length() < 8 || digits.length() > 15) {
            return false;
        }
        return allDigits(digits);
    }

    public static boolean isValidUsername(String s) {
        if (s.length() < 3 || s.length() > 20) {
            return false;
        }
        if (!isEnglishLetter(s.charAt(0))) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            boolean ok = isEnglishLetter(c) || isDigit(c) || c == '_';
            if (!ok) {
                return false;
            }
        }
        return true;
    }

    public static int countDigits(String s) {
        int count = 0;
        for (int i = 0; i < s.length(); i++) {
            if (isDigit(s.charAt(i))) {
                count++;
            }
        }
        return count;
    }

    public static int countUpper(String s) {
        int count = 0;
        for (int i = 0; i < s.length(); i++) {
            if (isUpper(s.charAt(i))) {
                count++;
            }
        }
        return count;
    }

    public static int countLower(String s) {
        int count = 0;
        for (int i = 0; i < s.length(); i++) {
            if (isLower(s.charAt(i))) {
                count++;
            }
        }
        return count;
    }

    
    public static String passwordProblem(String pw, String username) {
        if (pw.length() < 8 || pw.length() > 64) {
            return "Password must be 8-64 characters.";
        }
        if (countDigits(pw) < 1) {
            return "Password needs at least one digit.";
        }
        if (countUpper(pw) < 1) {
            return "Password needs at least one uppercase letter.";
        }
        if (countLower(pw) < 1) {
            return "Password needs at least one lowercase letter.";
        }
        if (pw.equals(username)) {
            return "Password must not be the same as the username.";
        }
        return "";
    }

    public static boolean isLeapYear(int y) {
        return (y % 4 == 0 && y % 100 != 0) || y % 400 == 0;
    }

    public static int daysInMonth(int m, int y) {
        if (m == 2) {
            if (isLeapYear(y)) {
                return 29;
            }
            return 28;
        }
        if (m == 4 || m == 6 || m == 9 || m == 11) {
            return 30;
        }
        return 31;
    }
}