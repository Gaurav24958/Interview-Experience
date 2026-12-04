import java.time.*;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import java.util.*;

// Day 11 practice, Levels 1-2: the notebook exercises (plus two new ones at the end) as one Java file.
// Fill in every TODO, then run:  java DateDrills.java   (from this folder)
// Don't change main() or check(): the tests are your spec. Hints: this day's notebooks
public class DateDrills {

    static String dayName(String iso) {
        // TODO
        return "";
    }

    static String lastDayOfMonth(String iso) {
        // TODO
        return "";
    }

    static String nthMonthly(String anchor, int n) {
        // TODO
        return "";
    }

    static boolean inWindow(String day, String start, String endExclusive) {
        // TODO
        return false;
    }

    static long daysInclusive(String from, String to) {
        // TODO
        return 0;
    }

    static int daysInMonth(String yearMonth) {
        // TODO
        return 0;
    }

    static long overlapDays(String aStart, String aEnd, String bStart, String bEnd) {
        // TODO
        return 0;
    }

    static long prorateDown(long priceCents, long used, long total) {
        // TODO
        return 0;
    }

    static long prorateHalfUp(long priceCents, long used, long total) {
        // TODO
        return 0;
    }

    static boolean isWeekend(String iso) {
        // TODO
        return false;
    }

    static String addBusinessDays(String iso, int n, Set<String> holidays) {
        // TODO
        return "";
    }

    static int positionInWeek(String iso, String weekStart) {
        // TODO
        return -1;
    }

    static String usToIso(String us) {
        // TODO
        return "";
    }

    // NEW: the first day of the NEXT month. "2026-01-31" -> "2026-02-01". (Careful: Concept 3.)
    static String nextMonthStart(String iso) {
        // TODO
        return "";
    }

    // NEW: how many Monday-Friday days are in [startInclusive, endExclusive)?
    static long businessDaysBetween(String startInclusive, String endExclusive) {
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
        check("dayName interview day", dayName("2026-11-11"), "WEDNESDAY");
        check("dayName new year 2027", dayName("2027-01-01"), "FRIDAY");
        check("lastDayOfMonth February", lastDayOfMonth("2026-02-10"), "2026-02-28");
        check("lastDayOfMonth leap February", lastDayOfMonth("2028-02-01"), "2028-02-29");
        check("lastDayOfMonth already last", lastDayOfMonth("2026-12-31"), "2026-12-31");
        check("nthMonthly clamps", nthMonthly("2026-01-31", 1), "2026-02-28");
        check("nthMonthly from the anchor", nthMonthly("2026-01-31", 2), "2026-03-31");
        check("nthMonthly n = 0", nthMonthly("2026-05-31", 0), "2026-05-31");
        check("inWindow start counts", inWindow("2026-11-01", "2026-11-01", "2026-12-01"), true);
        check("inWindow end doesn't", inWindow("2026-12-01", "2026-11-01", "2026-12-01"), false);
        check("daysInclusive March", daysInclusive("2026-03-01", "2026-03-31"), 31L);
        check("daysInclusive same day", daysInclusive("2026-11-11", "2026-11-11"), 1L);
        check("daysInMonth leap February", daysInMonth("2028-02"), 29);
        check("daysInMonth November", daysInMonth("2026-11"), 30);
        check("overlapDays inside", overlapDays("2026-11-01", "2026-12-01", "2026-11-20", "2026-11-25"), 5L);
        check("overlapDays touching", overlapDays("2026-11-01", "2026-12-01", "2026-12-01", "2026-12-05"), 0L);
        check("overlapDays apart", overlapDays("2026-01-01", "2026-01-10", "2026-05-01", "2026-05-10"), 0L);
        check("prorateDown 10/31 of 3000", prorateDown(3000, 10, 31), 967L);
        check("prorateHalfUp 10/31 of 3000", prorateHalfUp(3000, 10, 31), 968L);
        check("prorateHalfUp exactly .5", prorateHalfUp(101, 1, 2), 51L);
        check("prorateDown no overflow", prorateDown(5_000_000_000L, 15, 30), 2_500_000_000L);
        check("isWeekend Saturday", isWeekend("2026-11-07"), true);
        check("isWeekend Friday", isWeekend("2026-11-06"), false);
        check("addBusinessDays Friday + 1", addBusinessDays("2026-11-06", 1, none), "2026-11-09");
        check("addBusinessDays holiday Monday", addBusinessDays("2026-11-06", 1, new HashSet<>(List.of("2026-11-09"))), "2026-11-10");
        check("addBusinessDays n = 0", addBusinessDays("2026-11-07", 0, none), "2026-11-07");
        check("positionInWeek Sunday start", positionInWeek("2026-11-11", "SUNDAY"), 3);
        check("positionInWeek Sunday, Monday start", positionInWeek("2026-11-08", "MONDAY"), 6);
        check("usToIso", usToIso("01/15/2026"), "2026-01-15");
        check("nextMonthStart mid-month", nextMonthStart("2026-11-11"), "2026-12-01");
        check("nextMonthStart from the 31st", nextMonthStart("2026-01-31"), "2026-02-01");
        check("nextMonthStart December", nextMonthStart("2026-12-31"), "2027-01-01");
        check("businessDaysBetween one week", businessDaysBetween("2026-11-02", "2026-11-09"), 5L);
        check("businessDaysBetween weekend only", businessDaysBetween("2026-11-07", "2026-11-09"), 0L);
        check("businessDaysBetween empty", businessDaysBetween("2026-11-09", "2026-11-09"), 0L);
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
