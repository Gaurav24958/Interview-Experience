import java.time.*;
import java.util.*;

/*
 * Running example used in every comment below (official example 1):
 *
 *   year 2024, month 2, startDay 1 (Monday first)
 *   output = [0, 0, 0, 1, 2, 3, 4]
 *            [5, 6, 7, 8, 9,10,11]
 *            [12,13,14,15,16,17,18]
 *            [19,20,21,22,23,24,25]
 *            [26,27,28,29, 0, 0, 0]
 *   Weekdays are numbered 0 = Sunday ... 6 = Saturday.
 */
public class MonthlyCalendar {

    public static int[][] buildMonthlyCalendar(int year, int month, int startDay) {
        // Step 1: weekday of day 1 and the month's length
        // Input:  2024-02-01   Output: Thursday -> 4, length 29
        // Why:    java.time gives Monday = 1 ... Sunday = 7; "% 7" turns Sunday (7) into 0
        LocalDate first = LocalDate.of(year, month, 1);
        int firstWeekday = first.getDayOfWeek().getValue() % 7;
        int length = first.lengthOfMonth();

        // Step 2: which column does day 1 go in?
        // Input:  Thursday (4), week starts Monday (1)
        // Output: column (4 - 1 + 7) % 7 = 3   -> three zeros before day 1
        // Why:    + 7 keeps it positive when the weekday is smaller than startDay
        int firstColumn = (firstWeekday - startDay + 7) % 7;

        // Step 3: how many rows?
        // Input:  3 blanks + 29 days = 32 cells   Output: (32 + 6) / 7 = 5 rows
        // Why:    "+ 6 then divide" rounds UP, so a half-full last week still gets a row
        int rows = (firstColumn + length + 6) / 7;

        // Step 4: fill the cells. Java fills a new int array with 0s already.
        // Input:  day 1 -> cell 3, day 5 -> cell 7 (row 1, column 0)
        // Why:    cell number = firstColumn + day - 1; row = cell / 7, column = cell % 7
        int[][] grid = new int[rows][7];
        for (int day = 1; day <= length; day++) {
            int cell = firstColumn + day - 1;
            grid[cell / 7][cell % 7] = day;
        }
        return grid;
    }

    // ===== Tests (not part of the solution) =====
    static int passed = 0, failed = 0;

    static void check(String name, int[][] got, int[][] want) {
        if (Arrays.deepEquals(got, want)) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name + "\n   got:  " + Arrays.deepToString(got) + "\n   want: " + Arrays.deepToString(want));
        }
    }

    public static void main(String[] args) {
        check("official 1 (leap Feb, Monday first)", buildMonthlyCalendar(2024, 2, 1), new int[][]{{0, 0, 0, 1, 2, 3, 4},
                {5, 6, 7, 8, 9, 10, 11}, {12, 13, 14, 15, 16, 17, 18}, {19, 20, 21, 22, 23, 24, 25}, {26, 27, 28, 29, 0, 0, 0}});
        check("official 2 (exactly 4 weeks)", buildMonthlyCalendar(2021, 2, 1), new int[][]{{1, 2, 3, 4, 5, 6, 7},
                {8, 9, 10, 11, 12, 13, 14}, {15, 16, 17, 18, 19, 20, 21}, {22, 23, 24, 25, 26, 27, 28}});
        check("official 3 (6 rows)", buildMonthlyCalendar(2026, 8, 0), new int[][]{{0, 0, 0, 0, 0, 0, 1},
                {2, 3, 4, 5, 6, 7, 8}, {9, 10, 11, 12, 13, 14, 15}, {16, 17, 18, 19, 20, 21, 22}, {23, 24, 25, 26, 27, 28, 29},
                {30, 31, 0, 0, 0, 0, 0}});

        // Extra edge cases
        check("Nov 2026, Sunday first (Nov 1 is a Sunday)", buildMonthlyCalendar(2026, 11, 0), new int[][]{{1, 2, 3, 4, 5, 6, 7},
                {8, 9, 10, 11, 12, 13, 14}, {15, 16, 17, 18, 19, 20, 21}, {22, 23, 24, 25, 26, 27, 28}, {29, 30, 0, 0, 0, 0, 0}});
        check("Nov 2026, Saturday first", new int[][]{buildMonthlyCalendar(2026, 11, 6)[0]}, new int[][]{{0, 1, 2, 3, 4, 5, 6}});
        check("year 1900 is not a leap year", new int[][]{{buildMonthlyCalendar(1900, 2, 0)[4][3]}}, new int[][]{{28}});
        check("year 1, January (Monday)", new int[][]{buildMonthlyCalendar(1, 1, 1)[0]}, new int[][]{{1, 2, 3, 4, 5, 6, 7}});
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
