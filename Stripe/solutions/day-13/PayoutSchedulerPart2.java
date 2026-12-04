import java.util.*;

/*
 * Running example used in every comment below (official example 1):
 *
 *   merchants    = "cove,14,100", "acme,7,7", "bolt,5,10"      (name, first payout day, interval)
 *   transactions = "t1,1250,2,acme", "t2,800,7,acme", "t3,4000,4,bolt", "t4,999,5,bolt",
 *                  "t5,100,13,acme", "t6,50,13,bolt", "t7,1,10,cove"
 *   output       = "Day 5: bolt $40.00 [t3]"
 *                  "Day 7: acme $12.50 [t1]"
 *                  "Day 14: acme $9.00 [t2, t5]"
 *                  "Day 14: cove $0.01 [t7]"
 *                  "Day 15: bolt $10.49 [t4, t6]"
 */
public class PayoutSchedulerPart2 {

    public static String[] getMerchantPayouts(String[] merchants, String[] transactions) {
        // Step 1: merchant -> {first payout day, interval}
        // Input:  "acme,7,7"   Output: schedule {acme -> [7, 7]}
        HashMap<String, long[]> schedule = new HashMap<>();
        for (String m : merchants) {
            String[] f = m.split(",");
            schedule.put(f[0], new long[]{Long.parseLong(f[1]), Long.parseLong(f[2])});
        }

        // Step 2: put every transaction into its (payout day, merchant) group
        // Why:    TreeMap inside TreeMap = sorted by day, then by merchant name, for free
        TreeMap<Long, TreeMap<String, Long>> totals = new TreeMap<>();
        TreeMap<Long, TreeMap<String, List<String>>> ids = new TreeMap<>();
        for (String t : transactions) {
            String[] f = t.split(",");
            long amount = Long.parseLong(f[1]);
            long day = Long.parseLong(f[2]);
            String merchant = f[3];

            // Input:  t2 on day 7, acme pays 7, 14, 21...   Output: day 14 (7 is not AFTER 7)
            long payoutDay = nextPayoutAfter(day, schedule.get(merchant));

            if (!totals.containsKey(payoutDay)) {
                totals.put(payoutDay, new TreeMap<>());
            }
            if (!ids.containsKey(payoutDay)) {
                ids.put(payoutDay, new TreeMap<>());
            }
            long merchantTotal = 0;
            if (totals.get(payoutDay).containsKey(merchant)) {
                merchantTotal = totals.get(payoutDay).get(merchant);
            }
            totals.get(payoutDay).put(merchant, merchantTotal + amount);
            if (!ids.get(payoutDay).containsKey(merchant)) {
                ids.get(payoutDay).put(merchant, new ArrayList<>());
            }
            ids.get(payoutDay).get(merchant).add(f[0]);       // input order is kept
        }

        // Step 3: one line per (day, merchant), in TreeMap order
        // Input:  day 14 -> {acme: 900 [t2, t5], cove: 1 [t7]}
        // Output: "Day 14: acme $9.00 [t2, t5]", "Day 14: cove $0.01 [t7]"
        List<String> out = new ArrayList<>();
        for (long day : totals.keySet()) {
            for (String merchant : totals.get(day).keySet()) {
                long cents = totals.get(day).get(merchant);
                out.add("Day " + day + ": " + merchant + " " + dollars(cents)
                        + " [" + String.join(", ", ids.get(day).get(merchant)) + "]");
            }
        }
        return out.toArray(new String[0]);
    }

    // The merchant's first payout day STRICTLY after `day`.   s = {first, interval}
    //   Before the first payout:  day 2, acme [7, 7]  -> 7
    //   Otherwise: count the payouts already done ((day - first) / interval + 1), and take the next.
    //     day 7  -> (7 - 7) / 7 + 1  = 1 payout done (day 7)   -> 7 + 1 * 7 = 14
    //     day 13 -> (13 - 7) / 7 + 1 = 1 payout done           -> 14
    private static long nextPayoutAfter(long day, long[] s) {
        long first = s[0];
        long interval = s[1];
        if (day < first) {
            return first;
        }
        long payoutsDone = (day - first) / interval + 1;
        return first + payoutsDone * interval;
    }

    // Input:  1250 cents   Output: "$12.50"   (%02d pads the cents to 2 digits: 1 -> "01")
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
        check("official 1", getMerchantPayouts(new String[]{"cove,14,100", "acme,7,7", "bolt,5,10"},
                new String[]{"t1,1250,2,acme", "t2,800,7,acme", "t3,4000,4,bolt", "t4,999,5,bolt", "t5,100,13,acme",
                        "t6,50,13,bolt", "t7,1,10,cove"}),
                new String[]{"Day 5: bolt $40.00 [t3]", "Day 7: acme $12.50 [t1]", "Day 14: acme $9.00 [t2, t5]",
                        "Day 14: cove $0.01 [t7]", "Day 15: bolt $10.49 [t4, t6]"});
        check("official 2", getMerchantPayouts(new String[]{"zed,10,10", "amy,10,10"},
                new String[]{"x3,100,0,zed", "x2,200,3,amy", "x1,300,9,zed", "x4,400,10,amy"}),
                new String[]{"Day 10: amy $2.00 [x2]", "Day 10: zed $4.00 [x3, x1]", "Day 20: amy $4.00 [x4]"});
        check("official 3 (no transactions)", getMerchantPayouts(new String[]{"solo,10,5"}, new String[]{}), new String[]{});

        // Extra edge cases
        check("first payout day 0", getMerchantPayouts(new String[]{"m,0,5"}, new String[]{"a,100,0,m", "b,100,4,m"}),
                new String[]{"Day 5: m $2.00 [a, b]"});
        check("huge days need long", getMerchantPayouts(new String[]{"m,1000000000,1000000000"}, new String[]{"a,1,1000000000,m"}),
                new String[]{"Day 2000000000: m $0.01 [a]"});
        check("big total needs long", getMerchantPayouts(new String[]{"m,1,1"}, new String[]{"a,1000000000,0,m", "b,1000000000,0,m",
                "c,1000000000,0,m"}), new String[]{"Day 1: m $30000000.00 [a, b, c]"});
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
