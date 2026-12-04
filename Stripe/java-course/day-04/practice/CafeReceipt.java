import java.util.*;
import java.math.*;

// Day 4 practice, Level 3: cafe receipt (ORIGINAL teaching scenario).
// Full spec: the end of notebooks/02_Boundaries_State_and_Final_Exercise.ipynb
// Fill in parseLines and receipt, then run:  java CafeReceipt.java   (from this folder)
public class CafeReceipt {

    record Line(String item, String category, long unitCents, int qty) {}

    // Given helpers (reference answers to Exercises 0.1, 0.3 and 1.2)
    static long toCents(String euros) {
        String t = euros.strip();
        int dot = t.indexOf('.');
        if (dot == -1) {
            return Long.parseLong(t) * 100;
        }
        String fraction = t.substring(dot + 1);
        if (fraction.length() == 1) {
            fraction = fraction + "0";
        }
        return Long.parseLong(t.substring(0, dot)) * 100 + Long.parseLong(fraction);
    }

    static String formatEuros(long cents) {
        String sign = cents < 0 ? "-" : "";
        long abs = Math.abs(cents);
        return String.format("%s€%d.%02d", sign, abs / 100, abs % 100);
    }

    static long vatHalfUp(long netCents, String ratePercent) {
        BigDecimal rate = new BigDecimal(ratePercent).movePointLeft(2);
        return new BigDecimal(netCents).multiply(rate).setScale(0, RoundingMode.HALF_UP).longValueExact();
    }

    static List<Line> parseLines(String raw) {
        List<Line> lines = new ArrayList<>();
        // TODO
        return lines;
    }

    static List<String> receipt(String raw, int partySize) {
        List<String> out = new ArrayList<>();
        // TODO
        return out;
    }

    // ---------------- tests: don't edit below this line ----------------

    static int passed = 0, failed = 0;

    static void check(String name, Object got, Object want) {
        if (Objects.equals(got, want)) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name + "\n   got:  " + got + "\n   want: " + want);
        }
    }

    public static void main(String[] args) {
        String order1 = "item,category,unit_price,qty\nlatte,drink,3.50,2\nsandwich,food,6.95,1\nscone,food,2.5,3\n";
        check("L3 parse", parseLines(order1), List.of(new Line("latte", "drink", 350, 2), new Line("sandwich", "food", 695, 1), new Line("scone", "food", 250, 3)));
        check("L3 parse messy", parseLines("ITEM,Category,Unit_Price,QTY\n\n tea , DRINK , 2 , 1 "), List.of(new Line("tea", "drink", 200, 1)));
        check("L3 party of 4", receipt(order1, 4), List.of("latte x2 €7.00", "sandwich x1 €6.95", "scone x3 €7.50", "NET €21.45", "VAT €3.56", "TOTAL €25.01"));
        check("L3 party of 6 (boundary)", receipt(order1, 6), List.of("latte x2 €7.00", "sandwich x1 €6.95", "scone x3 €7.50", "NET €21.45", "VAT €3.56", "SERVICE €3.13", "TOTAL €28.14"));
        check("L3 party of 5", receipt(order1, 5).contains("SERVICE €3.13"), false);
        check("L3 unknown category is 23%", receipt("mug,merch,10,1", 1), List.of("mug x1 €10.00", "NET €10.00", "VAT €2.30", "TOTAL €12.30"));
        check("L3 empty order", receipt("", 8), List.of("NET €0.00", "VAT €0.00", "SERVICE €0.00", "TOTAL €0.00"));

        System.out.println(passed + " passed, " + failed + " failed");
    }
}
