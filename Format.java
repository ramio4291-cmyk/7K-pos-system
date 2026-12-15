public class Format {

    public static String pad(String s, int width) {
        String r = s;
        while (r.length() < width) {
            r = r + " ";
        }
        return r;
    }

    public static String pad2(int n) {                    
        if (n < 10) {
            return "0" + n;
        }
        return "" + n;
    }

    public static String formatDate(int key) {          
        int d = key % 100;
        int m = key / 100 % 100;
        int y = key / 10000;
        return pad2(d) + "/" + pad2(m) + "/" + y;
    }

    public static String hourLabel(int h) {
        return pad2(h) + ":00";
    }

   
    public static String mask(String s, int visible) {
        if (visible < 0 || visible > s.length()) {
            visible = 0;                                 
        }
        int hidden = s.length() - visible;
        String result = "";
        for (int i = 0; i < hidden; i++) {
            result = result + "*";
        }
        return result + s.substring(hidden);
    }
}