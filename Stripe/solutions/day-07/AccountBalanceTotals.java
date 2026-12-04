import java.util.*;

public class AccountBalanceTotals {

    public static String[] getAccountBalances(String[] transactions) {
        // account -> running balance. A TreeMap keeps the accounts sorted by name,
        // so the output is already in the required order when we read it back.
        TreeMap<String, Long> balances = new TreeMap<>();

        for (String transaction : transactions) {
            String[] parts = transaction.split(",");
            String account = parts[0].trim();
            long amount = Long.parseLong(parts[1].trim());   // negative = withdrawal

            long current = 0;
            if (balances.containsKey(account)) {
                current = balances.get(account);
            }
            balances.put(account, current + amount);
        }

        // Keep every account whose final balance isn't exactly 0 (negative ones too).
        List<String> output = new ArrayList<>();
        for (String account : balances.keySet()) {
            long balance = balances.get(account);
            if (balance != 0) {
                output.add(account + ":" + balance);
            }
        }
        return output.toArray(new String[0]);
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
        check("official example 1", getAccountBalances(new String[]{"account_A,100", "account_B,50", "account_A,-30", "account_C,200", "account_B,-50", "account_D,-25"}),
                new String[]{"account_A:70", "account_C:200", "account_D:-25"});
        check("official example 2 (empty)", getAccountBalances(new String[]{}), new String[]{});
        check("official example 3", getAccountBalances(new String[]{"acct_123,1000", "acct_123,500", "acct_321,400", "acct_321,-400"}),
                new String[]{"acct_123:1500"});
        check("sorted by name, not by first appearance", getAccountBalances(new String[]{"b,1", "a,2", "B,3"}),
                new String[]{"B:3", "a:2", "b:1"});
        check("an account that only withdraws is negative and kept", getAccountBalances(new String[]{"x,-5", "x,-5"}),
                new String[]{"x:-10"});
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
