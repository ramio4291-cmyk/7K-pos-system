public class Booking {

    private static int nextId = 1;    

    private int id;
    private int courtIndex;            
    private String customerName;
    private String customerPhone;
    private int date;                 
    private int startHour;
    private int hours;
    private int totalPrice;
    private int amountPaid;
    private boolean active;           

    public Booking(int courtIndex, String customerName, String customerPhone,
                   int date, int startHour, int hours, int totalPrice, int amountPaid) {
        this.id = nextId;
        nextId++;
        this.courtIndex = courtIndex;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.date = date;
        this.startHour = startHour;
        this.hours = hours;
        this.totalPrice = totalPrice;
        this.amountPaid = amountPaid;
        this.active = true;
    }

    public int getId() { return id; }
    public int getCourtIndex() { return courtIndex; }
    public String getCustomerName() { return customerName; }
    public String getCustomerPhone() { return customerPhone; }
    public int getDate() { return date; }
    public int getStartHour() { return startHour; }
    public int getHours() { return hours; }
    public int getEndHour() { return startHour + hours; }
    public int getTotalPrice() { return totalPrice; }
    public int getAmountPaid() { return amountPaid; }
    public int getBalance() { return totalPrice - amountPaid; }
    public boolean isActive() { return active; }

    // Returns true if the payment was accepted
    public boolean addPayment(int amount) {
        if (!active) {
            return false;
        }
        if (amount <= 0 || amount > getBalance()) {
            return false;
        }
        amountPaid += amount;
        return true;
    }

    
    public boolean cancel() {
        if (!active) {
            return false;
        }
        active = false;
        return true;
    }

    
    public boolean overlaps(int otherCourt, int otherDate, int otherStart, int otherHours) {
        if (!active) {
            return false;
        }
        if (courtIndex != otherCourt || date != otherDate) {
            return false;
        }
        return startHour < otherStart + otherHours && otherStart < getEndHour();
    }
}