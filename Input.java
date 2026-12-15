import java.util.Scanner;

public class Input {

    private static Scanner sc = new Scanner(System.in);

    public static String readLine(String prompt) {
        System.out.print(prompt);
        return sc.nextLine();
    }

    
    public static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            if (!sc.hasNextInt()) {                       
                System.out.println("Please enter a whole number.");
                sc.nextLine();                            
            } else {
                int v = sc.nextInt();
                sc.nextLine();                            
                if (v >= min && v <= max) {               
                    return v;
                }
                System.out.println("Must be between " + min + " and " + max + ".");
            }
        }
    }

    public static String readName(String prompt) {
        while (true) {
            String s = readLine(prompt);
            if (Validate.isValidName(s)) {
                return s;
            }
            System.out.println("Name: 2-40 characters, letters only (spaces, - ' . allowed).");
        }
    }

    public static String readPhone(String prompt) {
        while (true) {
            String s = readLine(prompt);
            if (Validate.isValidPhone(s)) {
                return s;
            }
            System.out.println("Phone: 8-15 digits, optionally starting with +.");
        }
    }

    public static String readUsername(String prompt) {
        while (true) {
            String s = readLine(prompt);
            if (Validate.isValidUsername(s)) {
                return s;
            }
            System.out.println("Username: 3-20 characters, start with a letter, then letters, digits or _.");
        }
    }

    public static boolean readYesNo(String prompt) {
        while (true) {
            String s = readLine(prompt + " (y/n): ");
            if (s.equalsIgnoreCase("y")) {
                return true;
            } else if (s.equalsIgnoreCase("n")) {
                return false;
            }
            System.out.println("Please answer y or n.");
        }
    }

    
    public static int readDate(String title, int minDate, int maxDate) {
        while (true) {
            System.out.println(title);
            int d = readInt("  Day (1-31): ", 1, 31);
            int m = readInt("  Month (1-12): ", 1, 12);
            int y = readInt("  Year (2025-2100): ", 2025, 2100);
            if (d > Validate.daysInMonth(m, y)) {
                System.out.println("That date does not exist. Try again.");
            } else {
                int key = y * 10000 + m * 100 + d;
                if (key < minDate || key > maxDate) {
                    System.out.println("The date must be between " + Format.formatDate(minDate)
                                       + " and " + Format.formatDate(maxDate) + ".");
                } else {
                    return key;
                }
            }
        }
    }
}