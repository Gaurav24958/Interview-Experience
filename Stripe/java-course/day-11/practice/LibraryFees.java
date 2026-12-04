import java.time.*;
import java.util.*;

// Day 11 practice, Level 3: Library late fees (an original problem; same spec as the end of Notebook 2).
//
// A library lends books for 14 days.
//  - dueDate(borrowed, holidays): borrowed + 14 days. If that is a weekend or a holiday,
//    move forward to the next business day.
//  - lateFee(borrowed, returned, holidays): 0 if returned on or before the due date. Otherwise
//    25 cents for each business day AFTER the due date, up to and including the return date,
//    capped at 500 cents.
// Dates are ISO strings ("2026-11-02"); holidays is a set of ISO strings.
//
// Treat it like an interview: say the plan out loud, code, then run:  java LibraryFees.java
public class LibraryFees {

    static String dueDate(String borrowed, Set<String> holidays) {
        // TODO
        return "";
    }

    static long lateFee(String borrowed, String returned, Set<String> holidays) {
        // TODO
        return 0;
    }

    // ===== Tests (don't change) =====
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
        Set<String> none = new HashSet<>();
        Set<String> h17 = new HashSet<>(List.of("2026-11-17"));
        Set<String> xmas = new HashSet<>(List.of("2026-12-25"));
        check("due, weekday", dueDate("2026-11-02", none), "2026-11-16");
        check("due, rolls past a weekend", dueDate("2026-10-31", none), "2026-11-16");
        check("due, rolls past a holiday and a weekend", dueDate("2026-12-11", xmas), "2026-12-28");
        check("on time", lateFee("2026-11-02", "2026-11-16", none), 0L);
        check("early", lateFee("2026-11-02", "2026-11-05", none), 0L);
        check("two days late", lateFee("2026-11-02", "2026-11-18", none), 50L);
        check("weekend not charged", lateFee("2026-11-02", "2026-11-21", none), 100L);
        check("holiday not charged", lateFee("2026-11-02", "2026-11-18", h17), 25L);
        check("borrowed on a Saturday", lateFee("2026-10-31", "2026-11-16", none), 0L);
        check("capped at 500", lateFee("2026-11-02", "2027-01-30", none), 500L);
        check("exactly 20 business days late = 500", lateFee("2026-11-02", "2026-12-14", none), 500L);
        check("19 business days late = 475", lateFee("2026-11-02", "2026-12-11", none), 475L);
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
