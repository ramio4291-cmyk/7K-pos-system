public class Bookings {

    public static String bookingLine(Booking b, User u) {
        String phone = b.getCustomerPhone();
        if (!u.getRole().equals("OWNER")) {
            phone = Format.mask(phone, 4);                
        }
        String status = "CONFIRMED";
        if (!b.isActive()) {
            status = "CANCELLED";
        }
        return "B" + b.getId() + "  " + Format.pad(Data.COURT_NAMES[b.getCourtIndex()], 10) + " "
             + Format.formatDate(b.getDate()) + "  " + Format.hourLabel(b.getStartHour()) + "-"
             + Format.hourLabel(b.getEndHour()) + "  " + Format.pad(b.getCustomerName(), 20) + " "
             + Format.pad(phone, 16) + " paid " + b.getAmountPaid() + "/" + b.getTotalPrice()
             + " EGP  " + status;
    }

    static void swap(int[] arr, int i, int j) {
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }

    
    public static void showSchedule() {
        int date = Input.readDate("Which day do you want to see?", 20250101, 21001231);
        int slots = Data.CLOSE_HOUR - Data.OPEN_HOUR;
        int[][] grid = new int[Data.COURT_NAMES.length][slots];    

        for (int i = 0; i < Data.bookingCount; i++) {
            Booking b = Data.bookings[i];
            if (b.isActive() && b.getDate() == date) {
                int mark = 1;                       
                if (b.getBalance() == 0) {
                    mark = 2;                       
                }
                for (int h = b.getStartHour(); h < b.getEndHour(); h++) {
                    grid[b.getCourtIndex()][h - Data.OPEN_HOUR] = mark;
                }
            }
        }

        System.out.println();
        System.out.println("Schedule for " + Format.formatDate(date));
        String header = Format.pad("Court", 12);
        for (int h = Data.OPEN_HOUR; h < Data.CLOSE_HOUR; h++) {
            header = header + Format.pad2(h) + " ";
        }
        System.out.println(header);

        for (int r = 0; r < grid.length; r++) {
            String row = Format.pad(Data.COURT_NAMES[r], 12);
            int free = 0;
            for (int c = 0; c < grid[r].length; c++) {
                if (grid[r][c] == 0) {
                    row = row + " . ";
                    free++;
                } else if (grid[r][c] == 1) {
                    row = row + " $ ";
                } else {
                    row = row + " # ";
                }
            }
            System.out.println(row + "  free hours: " + free);
        }
        System.out.println("Legend:  .  free     $  booked, balance due     #  paid in full");
    }

    
    public static void newBooking(User u) {
        if (Data.bookingCount >= Data.MAX_BOOKINGS) {
            System.out.println("The booking list is full. Please ask the owner for help.");
            return;
        }
        System.out.println();
        System.out.println("--- New booking ---");
        for (int i = 0; i < Data.COURT_NAMES.length; i++) {
            System.out.println("  " + (i + 1) + ". " + Data.COURT_NAMES[i]
                               + " (" + Data.courtPrices[i] + " EGP/hour)");
        }
        int court = Input.readInt("Court number: ", 1, Data.COURT_NAMES.length) - 1;

        int date = Input.readDate("Booking date (today up to one year ahead):", Data.today, Data.today + 10000);
        int start = Input.readInt("Start hour (" + Data.OPEN_HOUR + "-" + (Data.CLOSE_HOUR - 1) + "): ",
                                  Data.OPEN_HOUR, Data.CLOSE_HOUR - 1);
        int maxHours = Data.CLOSE_HOUR - start;
        if (maxHours > Data.MAX_HOURS_PER_BOOKING) {
            maxHours = Data.MAX_HOURS_PER_BOOKING;
        }
        int hours = Input.readInt("Number of hours (1-" + maxHours + "): ", 1, maxHours);

        if (Data.hasConflict(court, date, start, hours)) {
            System.out.println("Sorry, that time overlaps an existing booking. Check the day schedule.");
            return;
        }

        String name = Input.readName("Customer name: ");
        String phone = Input.readPhone("Customer phone: ");

        int total = Data.courtPrices[court] * hours;
        int deposit = Data.requiredDeposit(total);
        System.out.println();
        System.out.println("Total price: " + total + " EGP");
        System.out.println("Minimum deposit (" + Data.depositPercent + "%): " + deposit + " EGP");
        int paid = Input.readInt("Amount paid now (" + deposit + "-" + total + "): ", deposit, total);

        System.out.println();
        System.out.println(Data.COURT_NAMES[court] + "  " + Format.formatDate(date) + "  "
                           + Format.hourLabel(start) + "-" + Format.hourLabel(start + hours) + "  for " + name);
        System.out.println("Total " + total + " EGP, paid " + paid + " EGP, balance " + (total - paid) + " EGP");
        if (!Input.readYesNo("Save this booking")) {
            System.out.println("Booking was NOT saved.");
            return;
        }

        Booking b = new Booking(court, name, phone, date, start, hours, total, paid);
        Data.addBooking(b);
        Data.audit(u.getUsername(), "BOOKING B" + b.getId() + " created (" + Data.COURT_NAMES[court] + " "
                                    + Format.formatDate(date) + " " + Format.hourLabel(start) + ")");
        System.out.println("Booking saved. Booking number: B" + b.getId());
    }

    
    public static void listBookings(User u) {
        int date = Input.readDate("Which day?", 20250101, 21001231);

        int[] found = new int[Data.MAX_BOOKINGS];         
        int count = 0;
        for (int i = 0; i < Data.bookingCount; i++) {
            if (Data.bookings[i].getDate() == date) {
                found[count] = i;
                count++;
            }
        }

        
        for (int pass = 0; pass < count - 1; pass++) {
            boolean swapped = false;
            for (int j = 0; j < count - 1 - pass; j++) {
                if (Data.bookings[found[j]].getStartHour() > Data.bookings[found[j + 1]].getStartHour()) {
                    swap(found, j, j + 1);
                    swapped = true;
                }
            }
            if (!swapped) {
                break;
            }
        }

        System.out.println();
        System.out.println("Bookings on " + Format.formatDate(date) + " (earliest first)");
        if (count == 0) {
            System.out.println("No bookings on that day.");
        } else {
            for (int i = 0; i < count; i++) {
                System.out.println(bookingLine(Data.bookings[found[i]], u));
            }
            System.out.println(count + " booking(s).");
        }
    }

   
    public static void searchBookings(User u) {
        String term = Input.readName("Full customer name to search: ");
        int found = 0;
        for (int i = 0; i < Data.bookingCount; i++) {
            if (Data.bookings[i].getCustomerName().equals(term)) {
                System.out.println(bookingLine(Data.bookings[i], u));
                found++;
            }
        }
        if (found == 0) {
            System.out.println("No matching bookings.");
        } else {
            System.out.println(found + " booking(s) found.");
        }
    }

    static Booking askForBooking() {
        int id = Input.readInt("Booking number (for B003 type 3): ", 1, 999999);
        int index = Data.findBookingIndex(id, 0);
        if (index == -1) {
            System.out.println("No booking with that number.");
            return null;
        }
        return Data.bookings[index];
    }

   
    public static void recordPayment(User u) {
        Booking b = askForBooking();
        if (b == null) {
            return;
        }
        System.out.println(bookingLine(b, u));
        if (!b.isActive()) {
            System.out.println("This booking is cancelled, so no payment can be taken.");
            return;
        }
        if (b.getBalance() == 0) {
            System.out.println("This booking is already paid in full.");
            return;
        }
        System.out.println("Balance due: " + b.getBalance() + " EGP");
        int amount = Input.readInt("Amount received (1-" + b.getBalance() + "): ", 1, b.getBalance());
        if (!Input.readYesNo("Record " + amount + " EGP for B" + b.getId())) {
            System.out.println("Nothing was recorded.");
            return;
        }
        if (b.addPayment(amount)) {
            Data.audit(u.getUsername(), "PAYMENT B" + b.getId() + " +" + amount + " EGP");
            System.out.println("Payment recorded. New balance: " + b.getBalance() + " EGP");
        } else {
            System.out.println("The payment could not be recorded.");
        }
    }

   
    public static void cancelBooking(User u) {
        Booking b = askForBooking();
        if (b == null) {
            return;
        }
        System.out.println(bookingLine(b, u));
        if (!b.isActive()) {
            System.out.println("This booking is already cancelled.");
            return;
        }
        if (!Input.readYesNo("Cancel booking B" + b.getId() + " (this cannot be undone)")) {
            System.out.println("Booking was NOT cancelled.");
            return;
        }
        if (b.cancel()) {
            Data.audit(u.getUsername(), "CANCELLED B" + b.getId() + " (refund due " + b.getAmountPaid() + " EGP)");
            System.out.println("Booking cancelled. Refund due to customer: " + b.getAmountPaid() + " EGP");
        }
    }
}