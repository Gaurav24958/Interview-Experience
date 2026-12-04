import java.util.*;

/*
 * Running example used in every comment below (official example 1, month "2021-12"):
 *
 *   primaryRows    = "HSBC,123456,2021-12-01,2021-12-31,150"
 *                    "HSBC,123456,2019-05-01,2019-05-31,200"      (May 2019: skipped)
 *                    "BA,566376374,2021-12-01,2021-12-31,300"
 *   comparisonRows = "HSBC,123456,2021-12-01,2021-12-31,150"
 *                    "BA,566376374,2021-12-01,2021-12-31,250"
 *   output         = "BA,566376374,2021-12-31,300,Not Match"
 *                    "HSBC,123456,2021-12-31,150,Match"
 *
 * Row format: bank,account,startDate,endDate,balance. A row belongs to the month of its END date.
 */
public class MonthlyBalanceReconciliation {

    public static String[] reconcileMonthlyBalances(String[] primaryRows, String[] comparisonRows, String month) {

        // ---------- Step 1: comparison balances for the target month ----------
        // Input:  "BA,566376374,2021-12-01,2021-12-31,250"
        // Output: comparison {"BA|566376374" -> 250, "HSBC|123456" -> 150}
        // Why:    we only ever look these up by bank + account, so a HashMap is enough
        HashMap<String, Long> comparison = new HashMap<>();
        for (String text : comparisonRows) {
            String[] row = text.split(",");
            if (isInMonth(row[3], month)) {
                comparison.put(row[0] + "|" + row[1], Long.parseLong(row[4]));
            }
        }

        // ---------- Step 2: primary rows for the target month, sorted ----------
        // Input:  the three primary rows
        // Output: primary {BA -> {566376374 -> row}, HSBC -> {123456 -> row}}   (the 2019 row is skipped)
        // Why:    nested TreeMaps = sorted by bank, then by account, with no sorting code
        TreeMap<String, TreeMap<String, String[]>> primary = new TreeMap<>();
        for (String text : primaryRows) {
            String[] row = text.split(",");
            if (!isInMonth(row[3], month)) {
                continue;
            }
            if (!primary.containsKey(row[0])) {
                primary.put(row[0], new TreeMap<>());
            }
            primary.get(row[0]).put(row[1], row);
        }

        // ---------- Step 3: compare balances ----------
        // Input:  BA 300 vs 250, HSBC 150 vs 150
        // Output: "BA,566376374,2021-12-31,300,Not Match", "HSBC,123456,2021-12-31,150,Match"
        // Why:    only the balances are compared (dates may differ); no comparison row = Not Match
        List<String> output = new ArrayList<>();
        for (String bank : primary.keySet()) {
            for (String account : primary.get(bank).keySet()) {
                String[] row = primary.get(bank).get(account);
                long balance = Long.parseLong(row[4]);
                String key = bank + "|" + account;

                String verdict = "Not Match";
                if (comparison.containsKey(key) && comparison.get(key) == balance) {
                    verdict = "Match";
                }
                output.add(bank + "," + account + "," + row[3] + "," + row[4] + "," + verdict);
            }
        }
        return output.toArray(new String[0]);
    }

    // "2021-12-31" is in month "2021-12" when it starts with "2021-12-".
    // The trailing "-" stops "2021-1" from matching "2021-12-31".
    private static boolean isInMonth(String date, String month) {
        return date.startsWith(month + "-");
    }

    // ===== Tests (not part of the solution) =====
    static int passed = 0, failed = 0;

    static void check(String name, String[] got, String[] want) {
        if (Arrays.equals(got, want)) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name + "\n   got:  " + Arrays.toString(got) + "\n   want: " + Arrays.toString(want));
        }
    }

    public static void main(String[] args) {
        check("official 1", reconcileMonthlyBalances(new String[]{"HSBC,123456,2021-12-01,2021-12-31,150",
                "HSBC,123456,2019-05-01,2019-05-31,200", "BA,566376374,2021-12-01,2021-12-31,300"},
                new String[]{"HSBC,123456,2021-12-01,2021-12-31,150", "BA,566376374,2021-12-01,2021-12-31,250"}, "2021-12"),
                new String[]{"BA,566376374,2021-12-31,300,Not Match", "HSBC,123456,2021-12-31,150,Match"});
        check("official 2 (dates differ, missing comparison)", reconcileMonthlyBalances(new String[]{"BANK,001,2022-01-01,2022-01-31,-5",
                "BANK,002,2022-01-01,2022-01-31,0"}, new String[]{"BANK,001,2021-12-28,2022-01-15,-5", "OTHER,003,2022-01-01,2022-01-31,10"},
                "2022-01"), new String[]{"BANK,001,2022-01-31,-5,Match", "BANK,002,2022-01-31,0,Not Match"});
        check("official 3 (wrong year)", reconcileMonthlyBalances(new String[]{"HSBC,123456,2020-12-01,2020-12-31,150"},
                new String[]{"HSBC,123456,2021-12-01,2021-12-31,150"}, "2021-12"), new String[]{});

        // Extra edge cases
        check("comparison row in another month does not count", reconcileMonthlyBalances(new String[]{"B,1,2021-12-01,2021-12-31,5"},
                new String[]{"B,1,2021-11-01,2021-11-30,5"}, "2021-12"), new String[]{"B,1,2021-12-31,5,Not Match"});
        check("month 2021-1 is not 2021-12", reconcileMonthlyBalances(new String[]{"B,1,2021-12-01,2021-12-31,5"},
                new String[]{}, "2021-1"), new String[]{});
        check("leading zeros kept, sorted by bank then account", reconcileMonthlyBalances(new String[]{"Z,01,2021-12-01,2021-12-02,1",
                "A,2,2021-12-01,2021-12-02,1", "A,10,2021-12-01,2021-12-02,1"}, new String[]{"Z,1,2021-12-01,2021-12-02,1"}, "2021-12"),
                new String[]{"A,10,2021-12-02,1,Not Match", "A,2,2021-12-02,1,Not Match", "Z,01,2021-12-02,1,Not Match"});
        check("big negative balances compared as numbers", reconcileMonthlyBalances(new String[]{"B,1,2021-12-01,2021-12-31,-1000000000"},
                new String[]{"B,1,2021-12-05,2021-12-20,-1000000000"}, "2021-12"), new String[]{"B,1,2021-12-31,-1000000000,Match"});
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
