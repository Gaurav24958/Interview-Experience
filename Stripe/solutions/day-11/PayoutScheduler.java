import java.util.*;

/*
 * Running example used in every comment below (official example 1, payoutInterval = 7):
 *
 *   transactions = "txn_1,10050,1", "txn_2,39999,2", "txn_3,50000,4", "txn_4,29995,7",
 *                  "txn_5,24999,9", "txn_6,8050,15", "txn_7,15001,29"
 *   output       = "Day 7: $1000.49 [txn_1, txn_2, txn_3]"
 *                  "Day 14: $549.94 [txn_4, txn_5]"
 *                  "Day 21: $80.50 [txn_6]"
 *                  "Day 35: $150.01 [txn_7]"        (day 28 has nothing, so it is skipped)
 */
public class PayoutScheduler {

    public static String[] getPayouts(String[] transactions, int payoutInterval) {
        // payout day -> total cents, and payout day -> ids in input order.
        // TreeMap = payout days come out in increasing order for free.
        TreeMap<Long, Long> totals = new TreeMap<>();
        TreeMap<Long, List<String>> ids = new TreeMap<>();

        for (String line : transactions) {
            String[] f = line.split(",");
            String id = f[0];
            long amount = Long.parseLong(f[1]);
            long day = Long.parseLong(f[2]);

            // Input:  txn_4 on day 7, interval 7
            // Output: payout day (7 / 7 + 1) * 7 = 14
            // Why:    the FIRST payout day strictly AFTER the transaction day.
            //         day / interval = how many payouts already happened (on or before today);
            //         + 1 = the next one.   Days 0..6 -> 7, day 7 -> 14.
            long payoutDay = (day / payoutInterval + 1) * payoutInterval;

            // Input:  txn_1 (10050), txn_2 (39999), txn_3 (50000) all -> day 7
            // Output: totals {7 -> 100049}, ids {7 -> [txn_1, txn_2, txn_3]}
            if (!totals.containsKey(payoutDay)) {
                totals.put(payoutDay, 0L);
                ids.put(payoutDay, new ArrayList<>());
            }
            totals.put(payoutDay, totals.get(payoutDay) + amount);
            ids.get(payoutDay).add(id);
        }

        // Input:  {7 -> 100049, [txn_1, txn_2, txn_3]}
        // Output: "Day 7: $1000.49 [txn_1, txn_2, txn_3]"
        // Why:    only days that got a transaction are in the map, so empty payouts never print
        List<String> out = new ArrayList<>();
        for (long payoutDay : totals.keySet()) {
            out.add("Day " + payoutDay + ": " + dollars(totals.get(payoutDay))
                    + " [" + String.join(", ", ids.get(payoutDay)) + "]");
        }
        return out.toArray(new String[0]);
    }

    // Input:  100049 cents   Output: "$1000.49"
    // Input:  8050 cents     Output: "$80.50"   (%02d pads the cents to 2 digits: 5 -> "05")
    private static String dollars(long cents) {
        return "$" + (cents / 100) + "." + String.format("%02d", cents % 100);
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
        check("official 1", getPayouts(new String[]{"txn_1,10050,1", "txn_2,39999,2", "txn_3,50000,4", "txn_4,29995,7",
                "txn_5,24999,9", "txn_6,8050,15", "txn_7,15001,29"}, 7),
                new String[]{"Day 7: $1000.49 [txn_1, txn_2, txn_3]", "Day 14: $549.94 [txn_4, txn_5]",
                        "Day 21: $80.50 [txn_6]", "Day 35: $150.01 [txn_7]"});
        check("official 2 (unordered, interval 2)", getPayouts(new String[]{"later,1,4", "first,199,0", "edge,200,2", "same,5,0"}, 2),
                new String[]{"Day 2: $2.04 [first, same]", "Day 4: $2.00 [edge]", "Day 6: $0.01 [later]"});

        // Extra edge cases
        check("empty input", getPayouts(new String[]{}, 7), new String[]{});
        check("zero-cent payout still shows", getPayouts(new String[]{"z,0,3"}, 7), new String[]{"Day 7: $0.00 [z]"});
        check("interval 1: every day pays next day", getPayouts(new String[]{"a,100,0", "b,100,1"}, 1),
                new String[]{"Day 1: $1.00 [a]", "Day 2: $1.00 [b]"});
        check("huge day and interval need long", getPayouts(new String[]{"x,1,1000000000"}, 1000000000),
                new String[]{"Day 2000000000: $0.01 [x]"});
        check("large total", getPayouts(new String[]{"a,1000000000,0", "b,1000000000,0", "c,1000000000,0"}, 5),
                new String[]{"Day 5: $30000000.00 [a, b, c]"});
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
