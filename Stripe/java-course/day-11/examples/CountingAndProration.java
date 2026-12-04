import java.math.*;
import java.time.*;
import java.time.temporal.ChronoUnit;

// Day 11 example, Concepts 5-7: counting days, YearMonth, prorating cents.
// Run:  java CountingAndProration.java
// Expected output:
//   5. Mar 1 -> Mar 31: between = 30, both ends = 31
//      Mar 1 -> Apr 1 (half-open, all of March) = 31
//      backwards = -30
//      weekdays in [Mar 1, Mar 8) = 5
//   6. 2026-02: 28 days, 2026-02-01 to 2026-02-28; the month of 2026-11-11 is 2026-11
//   7. divide first (wrong): 960
//      multiply first, down: 967
//      half up (integer trick): 968
//      half up (BigDecimal):    968
//      up: 968
public class CountingAndProration {
    public static void main(String[] args) {
        // Concept 5: DAYS.between excludes the end; +1 to include both ends
        LocalDate mar1 = LocalDate.parse("2026-03-01");
        LocalDate mar31 = LocalDate.parse("2026-03-31");
        System.out.println("5. Mar 1 -> Mar 31: between = " + ChronoUnit.DAYS.between(mar1, mar31)
                + ", both ends = " + (ChronoUnit.DAYS.between(mar1, mar31) + 1));
        System.out.println("   Mar 1 -> Apr 1 (half-open, all of March) = "
                + ChronoUnit.DAYS.between(mar1, LocalDate.parse("2026-04-01")));
        System.out.println("   backwards = " + ChronoUnit.DAYS.between(mar31, mar1));
        int weekdays = 0;
        for (LocalDate d = mar1; d.isBefore(LocalDate.parse("2026-03-08")); d = d.plusDays(1)) {
            DayOfWeek w = d.getDayOfWeek();
            if (w != DayOfWeek.SATURDAY && w != DayOfWeek.SUNDAY) {
                weekdays++;
            }
        }
        System.out.println("   weekdays in [Mar 1, Mar 8) = " + weekdays);

        // Concept 6: YearMonth
        YearMonth feb = YearMonth.parse("2026-02");
        System.out.println("6. " + feb + ": " + feb.lengthOfMonth() + " days, " + feb.atDay(1) + " to " + feb.atEndOfMonth()
                + "; the month of 2026-11-11 is " + YearMonth.from(LocalDate.parse("2026-11-11")));

        // Concept 7: prorating 3000 cents for 10 of 31 days
        long price = 3000, used = 10, days = 31;
        System.out.println("7. divide first (wrong): " + (price / days * used));
        System.out.println("   multiply first, down: " + (price * used / days));
        System.out.println("   half up (integer trick): " + ((price * used + days / 2) / days));
        System.out.println("   half up (BigDecimal):    "
                + new BigDecimal(price * used).divide(new BigDecimal(days), 0, RoundingMode.HALF_UP));
        System.out.println("   up: " + ((price * used + days - 1) / days));
    }
}
