import java.util.*;
import java.math.*;

// Day 4 practice, Levels 1-2: the notebook exercises as one interview-style Java file.
// Fill in every TODO, then run:  java MoneyDrills.java   (from this folder)
// Don't change main() or check(): the tests are your spec. Hints: this day's notebooks
public class MoneyDrills {



    static String formatEuros(long cents) {
        // TODO
        return "";
    }

    static List<Long> splitBill(long totalCents, int people) {
        List<Long> shares = new ArrayList<>();
        // TODO
        return shares;
    }

    static long parseEurosToCents(String text) {
        // TODO
        return 0;
    }

    static long bpsDown(long amountCents, long bps) {
        // TODO
        return 0;
    }

    static long bpsHalfUp(long amountCents, long bps) {
        // TODO
        return 0;
    }

    static long vatHalfUp(long netCents, String ratePercent) {
        // TODO
        return 0;
    }

    static long vatPerLine(List<Long> netLines, String ratePercent) {
        // TODO
        return 0;
    }

    static long vatOnTotal(List<Long> netLines, String ratePercent) {
        // TODO
        return 0;
    }

    static long lateFeeCents(int daysLate) {
        // TODO
        return 0;
    }

    static boolean isStudentRate(int age) {
        return age > 18 && age < 25;      // TODO: fix me
    }

    static List<String> deniedEntries(List<String> events, int capacity) {
        List<String> denied = new ArrayList<>();
        // TODO
        return denied;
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
        check("0.1 normal", formatEuros(1205), "€12.05");
        check("0.1 small", formatEuros(7), "€0.07");
        check("0.1 zero", formatEuros(0), "€0.00");
        check("0.1 negative", formatEuros(-350), "-€3.50");
        check("0.1 large", formatEuros(123456789012L), "€1234567890.12");

        check("0.2 uneven", splitBill(1000, 3), List.of(334L, 333L, 333L));
        check("0.2 even", splitBill(900, 3), List.of(300L, 300L, 300L));
        check("0.2 two leftover", splitBill(1001, 3).toString(), "[334, 334, 333]");
        check("0.2 fewer cents than people", splitBill(2, 4), List.of(1L, 1L, 0L, 0L));
        long sum02 = 0;
        for (long s : splitBill(9999999999L, 7)) { sum02 += s; }
        check("0.2 shares add up", sum02, 9999999999L);

        check("0.3 two decimals", parseEurosToCents("12.05"), 1205L);
        check("0.3 one decimal", parseEurosToCents("12.5"), 1250L);
        check("0.3 whole", parseEurosToCents("7"), 700L);
        check("0.3 under one euro", parseEurosToCents("0.99"), 99L);
        check("0.3 spaces", parseEurosToCents(" 3.50 "), 350L);
        check("0.3 big", parseEurosToCents("25000000.00"), 2500000000L);

        check("1.1 down exact", bpsDown(100, 2900), 29L);
        check("1.1 down drops fraction", bpsDown(1050, 1350), 141L);
        check("1.1 half up rounds .75", bpsHalfUp(1050, 1350), 142L);
        check("1.1 half up exactly .5", bpsHalfUp(2, 2500), 1L);
        check("1.1 half up below .5", bpsHalfUp(1, 4999), 0L);
        check("1.1 large amount", bpsDown(5_000_000_000L, 290), 145_000_000L);

        check("1.2 13.5% of 1050", vatHalfUp(1050, "13.5"), 142L);
        check("1.2 23% of 1000", vatHalfUp(1000, "23"), 230L);
        check("1.2 23% of 333 = 76.59", vatHalfUp(333, "23"), 77L);
        check("1.2 half exactly", vatHalfUp(2, "25"), 1L);
        check("1.2 zero", vatHalfUp(0, "23"), 0L);
        check("1.2 the 0.29 trap", vatHalfUp(100, "29"), 29L);

        check("1.3 per line", vatPerLine(List.of(10L, 10L, 10L), "13.5"), 3L);
        check("1.3 on total", vatOnTotal(List.of(10L, 10L, 10L), "13.5"), 4L);
        check("1.3 same when no fractions", vatPerLine(List.of(1000L, 2000L), "23"), vatOnTotal(List.of(1000L, 2000L), "23"));
        check("1.3 empty", vatPerLine(List.of(), "23"), 0L);

        check("2.1 on time", lateFeeCents(0), 0L);
        check("2.1 day 14 is free (boundary)", lateFeeCents(14), 0L);
        check("2.1 day 15 pays 1 day", lateFeeCents(15), 25L);
        check("2.1 just under the cap", lateFeeCents(53), 975L);
        check("2.1 exactly the cap", lateFeeCents(54), 1000L);
        check("2.1 capped", lateFeeCents(400), 1000L);

        check("2.2 age 17", isStudentRate(17), false);
        check("2.2 age 18", isStudentRate(18), true);
        check("2.2 age 19", isStudentRate(19), true);
        check("2.2 age 24", isStudentRate(24), true);
        check("2.2 age 25", isStudentRate(25), true);
        check("2.2 age 26", isStudentRate(26), false);

        List<String> ev23 = List.of("in ana", "in ben", "in cy", "out ana", "in cy", "in dee", "out zed", "out ben", "in dee");
        check("2.3 capacity 2", deniedEntries(ev23, 2), List.of("cy", "dee"));
        check("2.3 big room", deniedEntries(ev23, 10), List.of());
        check("2.3 capacity 0", deniedEntries(List.of("in a", "in b"), 0), List.of("a", "b"));
        check("2.3 no events", deniedEntries(List.of(), 1), List.of());

        System.out.println(passed + " passed, " + failed + " failed");
    }
}
