import java.util.*;

/*
 * Running example used in every comment below (official example 1):
 *
 *   rows    = "HSBC,123456,2021-12-01,2021-12-31,150"
 *             "HSBC,123456,2019-05-01,2019-05-31,200"
 *             "BA,566376374,2021-12-01,2021-12-31,300"
 *   bank    = "HSBC", account = "123456"
 *   answer  = "150"    (the 2021 row ends later than the 2019 row)
 */
public class LatestBankBalance {

    public static String latestBankBalance(String[] rows, String bankName, String accountName) {
        String latestEndDate = "";     // "" = no matching row seen yet
        String latestBalance = "";

        for (String row : rows) {
            // Input:  "HSBC,123456,2021-12-01,2021-12-31,150"
            // Output: bank HSBC, account 123456, endDate 2021-12-31, balance 150
            String[] f = row.split(",");
            String bank = f[0];
            String account = f[1];
            String endDate = f[3];
            String balance = f[4];

            // Only this exact bank AND this exact account (as text: "001" is not "1")
            if (!bank.equals(bankName) || !account.equals(accountName)) {
                continue;
            }

            // Keep the row with the LATEST end date.
            // Why compareTo works: "YYYY-MM-DD" dates are fixed-width, so text order = date order.
            //   "2021-12-31" vs "2019-05-31" -> the 2021 row wins -> 150
            if (latestEndDate.isEmpty() || endDate.compareTo(latestEndDate) > 0) {
                latestEndDate = endDate;
                latestBalance = balance;
            }
        }
        return latestBalance;          // still "" if no row matched
    }

    // ===== Tests (not part of the solution) =====
    static int passed = 0, failed = 0;

    static void check(String name, String got, String want) {
        if (got.equals(want)) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name + "\n   got:  " + got + "\n   want: " + want);
        }
    }

    public static void main(String[] args) {
        String[] rows = {"HSBC,123456,2021-12-01,2021-12-31,150", "HSBC,123456,2019-05-01,2019-05-31,200",
                "BA,566376374,2021-12-01,2021-12-31,300"};
        check("official 1", latestBankBalance(rows, "HSBC", "123456"), "150");
        check("official 2 (leading zeros, balance 0)", latestBankBalance(new String[]{"BANK,001,2024-12-01,2024-12-31,-20",
                "BANK,001,2025-01-01,2025-01-31,0", "BANK,1,2025-02-01,2025-02-28,999"}, "BANK", "001"), "0");
        check("official 3 (no match)", latestBankBalance(rows, "HSBC", "missing"), "");

        // Extra edge cases
        check("latest row comes first in the input", latestBankBalance(new String[]{"B,1,2025-03-01,2025-03-31,5",
                "B,1,2025-01-01,2025-01-31,9"}, "B", "1"), "5");
        check("same account number at another bank", latestBankBalance(new String[]{"X,1,2025-01-01,2025-01-31,5",
                "Y,1,2025-09-01,2025-09-30,7"}, "X", "1"), "5");
        check("negative balance", latestBankBalance(new String[]{"B,1,2025-01-01,2025-01-31,-42"}, "B", "1"), "-42");
        check("startDate doesn't decide", latestBankBalance(new String[]{"B,1,2020-01-01,2025-06-30,1",
                "B,1,2025-06-01,2025-06-29,2"}, "B", "1"), "1");
        check("no rows", latestBankBalance(new String[]{}, "B", "1"), "");
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
