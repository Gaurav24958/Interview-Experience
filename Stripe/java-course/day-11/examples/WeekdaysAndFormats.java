import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

// Day 11 example, Concepts 8-11: DayOfWeek, business days, week position, other formats.
// Run:  java WeekdaysAndFormats.java
// Expected output:
//   8. FRIDAY = 5, +3 = MONDAY, valueOf("SUNDAY") = 7
//   9. Fri 2026-11-06 + 1 business day = 2026-11-09
//      ... with Mon 11-09 a holiday = 2026-11-10
//      Wed 2026-11-11 + 3 business days = 2026-11-16
//   10. Wednesday in a week starting MONDAY -> position 2
//   10. Wednesday in a week starting SUNDAY -> position 3
//   10. Wednesday in a week starting SATURDAY -> position 4
//       -6 % 7 = -6  (why we add 7 first)
//   11. US 01/15/2026 -> ISO 2026-01-15 -> Irish 15/01/2026
//       17:45 after the 17:00 cutoff? true -> counts on 2026-11-09
public class WeekdaysAndFormats {

    static boolean isBusinessDay(LocalDate d, Set<LocalDate> holidays) {
        DayOfWeek w = d.getDayOfWeek();
        return w != DayOfWeek.SATURDAY && w != DayOfWeek.SUNDAY && !holidays.contains(d);
    }

    static LocalDate addBusinessDays(LocalDate d, int n, Set<LocalDate> holidays) {
        int added = 0;
        while (added < n) {
            d = d.plusDays(1);
            if (isBusinessDay(d, holidays)) {
                added++;
            }
        }
        return d;
    }

    public static void main(String[] args) {
        // Concept 8: DayOfWeek
        DayOfWeek fri = LocalDate.parse("2026-11-06").getDayOfWeek();
        System.out.println("8. " + fri + " = " + fri.getValue() + ", +3 = " + fri.plus(3)
                + ", valueOf(\"SUNDAY\") = " + DayOfWeek.valueOf("SUNDAY").getValue());

        // Concept 9: business days
        Set<LocalDate> none = new HashSet<>();
        Set<LocalDate> mondayOff = new HashSet<>(List.of(LocalDate.parse("2026-11-09")));
        LocalDate friday = LocalDate.parse("2026-11-06");
        System.out.println("9. Fri 2026-11-06 + 1 business day = " + addBusinessDays(friday, 1, none));
        System.out.println("   ... with Mon 11-09 a holiday = " + addBusinessDays(friday, 1, mondayOff));
        System.out.println("   Wed 2026-11-11 + 3 business days = " + addBusinessDays(LocalDate.parse("2026-11-11"), 3, none));

        // Concept 10: position in a week that starts on any day
        LocalDate wed = LocalDate.parse("2026-11-11");
        for (DayOfWeek start : new DayOfWeek[]{DayOfWeek.MONDAY, DayOfWeek.SUNDAY, DayOfWeek.SATURDAY}) {
            int pos = (wed.getDayOfWeek().getValue() - start.getValue() + 7) % 7;
            System.out.println("10. Wednesday in a week starting " + start + " -> position " + pos);
        }
        System.out.println("    -6 % 7 = " + (-6 % 7) + "  (why we add 7 first)");

        // Concept 11: other formats and times
        DateTimeFormatter us = DateTimeFormatter.ofPattern("MM/dd/yyyy");
        DateTimeFormatter eu = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate d = LocalDate.parse("01/15/2026", us);
        System.out.println("11. US 01/15/2026 -> ISO " + d + " -> Irish " + d.format(eu));
        LocalDateTime t = LocalDateTime.parse("2026-11-06T17:45");
        System.out.println("    17:45 after the 17:00 cutoff? " + t.toLocalTime().isAfter(LocalTime.parse("17:00"))
                + " -> counts on " + addBusinessDays(t.toLocalDate(), 1, none));
    }
}
