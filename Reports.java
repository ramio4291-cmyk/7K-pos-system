public class Reports {

    
    public static void courtStatistics() {
        int courts = Data.COURT_NAMES.length;
        int[] count = new int[courts];
        int[] hours = new int[courts];
        int[] revenue = new int[courts];
        int[] collected = new int[courts];
        int totalHours = 0;

        for (int i = 0; i < Data.bookingCount; i++) {
            Booking b = Data.bookings[i];
            if (b.isActive()) {
                int c = b.getCourtIndex();
                count[c]++;
                hours[c] += b.getHours();
                revenue[c] += b.getTotalPrice();
                collected[c] += b.getAmountPaid();
                totalHours += b.getHours();
            }
        }

        System.out.println();
        System.out.println(Format.pad("Court", 12) + Format.pad("Bookings", 10) + Format.pad("Hours", 8)
                           + Format.pad("Share", 9) + Format.pad("Revenue", 10) + "Collected");
        int busiest = 0;
        for (int c = 0; c < courts; c++) {
            double share = 0;
            if (totalHours > 0) {
                share = (double) hours[c] * 100 / totalHours;     // cast BEFORE dividing
            }
            System.out.println(Format.pad(Data.COURT_NAMES[c], 12) + Format.pad("" + count[c], 10)
                               + Format.pad("" + hours[c], 8) + Format.pad(Math.round(share) + "%", 9)
                               + Format.pad("" + revenue[c], 10) + collected[c]);
            if (hours[c] > hours[busiest]) {
                busiest = c;
            }
        }
        if (totalHours > 0) {
            System.out.println("Busiest court: " + Data.COURT_NAMES[busiest]);
        }
    }

    
    public static void revenueSummary() {
        int totalValue = 0;
        int totalPaid = 0;
        int cancelled = 0;
        for (int i = 0; i < Data.bookingCount; i++) {
            if (Data.bookings[i].isActive()) {
                totalValue += Data.bookings[i].getTotalPrice();
                totalPaid += Data.bookings[i].getAmountPaid();
            } else {
                cancelled++;
            }
        }
        int confirmed = Data.bookingCount - cancelled;

        System.out.println();
        System.out.println("--- Revenue summary ---");
        System.out.println("Confirmed bookings : " + confirmed);
        System.out.println("Booked value       : " + totalValue + " EGP");
        System.out.println("Collected so far   : " + totalPaid + " EGP");
        System.out.println("Still to collect   : " + (totalValue - totalPaid) + " EGP");
        if (confirmed > 0) {
            double average = (double) totalValue / confirmed;     
            System.out.println("Average booking    : " + Math.round(average) + " EGP");
        }
        if (Data.bookingCount > 0) {
            double rate = (double) cancelled * 100 / Data.bookingCount;
            System.out.println("Cancellation rate  : " + Math.round(rate) + "%  ("
                               + cancelled + " of " + Data.bookingCount + ")");
        }
    }
}
