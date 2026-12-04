import java.time.*;

// Day 11 example, Concepts 1-4: making, reading, changing and comparing LocalDates.
// Run:  java DateBasics.java
// Expected output:
//   1. 2026-11-11 is a WEDNESDAY, month 11 (NOVEMBER), 30 days in the month
//   2. after today.plusDays(5) alone: 2026-11-06
//      after today = today.plusDays(5): 2026-11-11
//      2026-12-31 + 1 day = 2027-01-01
//   3. month 1: chained 2026-02-28   from anchor 2026-02-28
//   3. month 2: chained 2026-03-28   from anchor 2026-03-31
//   3. month 3: chained 2026-04-28   from anchor 2026-04-30
//   4. a.isAfter(b) = true, a.compareTo(b) = 4, a.equals(2026-01-05) = true
//      2026-10-31 in [2026-11-01, 2026-12-01)? false
//      2026-11-01 in [2026-11-01, 2026-12-01)? true
//      2026-11-30 in [2026-11-01, 2026-12-01)? true
//      2026-12-01 in [2026-11-01, 2026-12-01)? false
public class DateBasics {
    public static void main(String[] args) {
        // Concept 1: make and read
        LocalDate interview = LocalDate.parse("2026-11-11");
        System.out.println("1. " + interview + " is a " + interview.getDayOfWeek()
                + ", month " + interview.getMonthValue() + " (" + interview.getMonth() + "), "
                + interview.lengthOfMonth() + " days in the month");

        // Concept 2: immutable -> plus returns a NEW date
        LocalDate today = LocalDate.of(2026, 11, 6);
        today.plusDays(5);                                  // result thrown away
        System.out.println("2. after today.plusDays(5) alone: " + today);
        today = today.plusDays(5);                          // keep it
        System.out.println("   after today = today.plusDays(5): " + today);
        System.out.println("   2026-12-31 + 1 day = " + LocalDate.parse("2026-12-31").plusDays(1));

        // Concept 3: month-end clamping, and why to add from the anchor
        LocalDate anchor = LocalDate.parse("2026-01-31");
        LocalDate chained = anchor;
        LocalDate fromAnchor;
        for (int n = 1; n <= 3; n++) {
            chained = chained.plusMonths(1);
            fromAnchor = anchor.plusMonths(n);
            System.out.println("3. month " + n + ": chained " + chained + "   from anchor " + fromAnchor);
        }

        // Concept 4: comparing
        LocalDate a = LocalDate.parse("2026-01-05");
        LocalDate b = LocalDate.parse("2026-01-01");
        System.out.println("4. a.isAfter(b) = " + a.isAfter(b) + ", a.compareTo(b) = " + a.compareTo(b)
                + ", a.equals(2026-01-05) = " + a.equals(LocalDate.of(2026, 1, 5)));
        LocalDate start = LocalDate.parse("2026-11-01");
        LocalDate end = LocalDate.parse("2026-12-01");
        for (String s : new String[]{"2026-10-31", "2026-11-01", "2026-11-30", "2026-12-01"}) {
            LocalDate d = LocalDate.parse(s);
            boolean inside = !d.isBefore(start) && d.isBefore(end);
            System.out.println("   " + s + " in [2026-11-01, 2026-12-01)? " + inside);
        }
    }
}
