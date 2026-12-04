import java.util.*;

public class AccountBalanceOverdraft {

    public static String[] rejectedTransactions(String[] transactions) {
        // account -> balance after the ACCEPTED transactions only. Every account starts at 0.
        HashMap<String, Long> balances = new HashMap<>();
        List<String> rejected = new ArrayList<>();

        for (String transaction : transactions) {
            String[] parts = transaction.split(",");
            String account = parts[0].trim();
            long amount = Long.parseLong(parts[1].trim());

            long current = 0;
            if (balances.containsKey(account)) {
                current = balances.get(account);
            }
            long after = current + amount;

            // CHECK first, CHANGE second: work out the new balance, and only save it if it's allowed.
            if (after < 0) {
                rejected.add(transaction);       // keep the original text; the balance is NOT touched
            } else {
                balances.put(account, after);    // exactly 0 is allowed
            }
        }
        return rejected.toArray(new String[0]);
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
        check("official example 1", rejectedTransactions(new String[]{"account_A,100", "account_A,-150", "account_B,50", "account_A,-80", "account_B,-100"}),
                new String[]{"account_A,-150", "account_B,-100"});
        check("official example 2 (exactly 0 is allowed)", rejectedTransactions(new String[]{"account_A,40", "account_A,-40", "account_A,-1"}),
                new String[]{"account_A,-1"});
        check("official example 3", rejectedTransactions(new String[]{"acct_123,1000", "acct_123,500", "acct_321,400", "acct_321,-500"}),
                new String[]{"acct_321,-500"});
        check("a rejection leaves the balance untouched for later rows", rejectedTransactions(new String[]{"a,10", "a,-20", "a,-10"}),
                new String[]{"a,-20"});
        check("first-ever transaction is a withdrawal", rejectedTransactions(new String[]{"z,-1", "z,1"}), new String[]{"z,-1"});
        check("no rejections", rejectedTransactions(new String[]{"a,5", "a,-5"}), new String[]{});
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
