import java.util.*;

/*
 * Running example used in every comment below (official example 1):
 *
 *   merchants    = "cove,14,100,1", "acme,7,7,3", "bolt,5,10,0"   (name, first payout, interval, hold days)
 *   transactions = "t1,1250,2,acme", "t2,800,5,acme", "t3,4000,4,bolt", "t4,999,5,bolt",
 *                  "t5,100,11,acme", "t6,50,13,bolt", "t7,1,10,cove"
 *   output       = "Day 5: bolt $40.00 [t3]"
 *                  "Day 7: acme $12.50 [t1]"
 *                  "Day 14: acme $9.00 [t2, t5]"
 *                  "Day 14: cove $0.01 [t7]"
 *                  "Day 15: bolt $10.49 [t4, t6]"
 */
public class PayoutSchedulerPart3 {

    public static String[] getHeldPayouts(String[] merchants, String[] transactions) {
        // Step 1: merchant -> {first payout day, interval, hold days}
        // Input:  "acme,7,7,3"   Output: schedule {acme -> [7, 7, 3]}
        HashMap<String, long[]> schedule = new HashMap<>();
        for (String m : merchants) {
            String[] f = m.split(",");
            schedule.put(f[0], new long[]{Long.parseLong(f[1]), Long.parseLong(f[2]), Long.parseLong(f[3])});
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

            // Input:  t2 on day 5, acme [7, 7, hold 3]
            // Output: earliest allowed day 8 -> first payout after 7 -> 14
            // Why:    "first payout ON or after X" = "first payout AFTER X - 1",
            //         and even with hold 0 the wait is at least 1 day (never the same day)
            long[] s = schedule.get(merchant);
            long wait = Math.max(s[2], 1);
            long payoutDay = nextPayoutAfter(day + wait - 1, s);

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

    // The merchant's first payout day STRICTLY after `day`.   s = {first, interval, hold}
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
        check("official 1", getHeldPayouts(new String[]{"cove,14,100,1", "acme,7,7,3", "bolt,5,10,0"},
                new String[]{"t1,1250,2,acme", "t2,800,5,acme", "t3,4000,4,bolt", "t4,999,5,bolt", "t5,100,11,acme",
                        "t6,50,13,bolt", "t7,1,10,cove"}),
                new String[]{"Day 5: bolt $40.00 [t3]", "Day 7: acme $12.50 [t1]", "Day 14: acme $9.00 [t2, t5]",
                        "Day 14: cove $0.01 [t7]", "Day 15: bolt $10.49 [t4, t6]"});
        check("official 2", getHeldPayouts(new String[]{"weekly,3,3,10", "daily,1,1,0"},
                new String[]{"b,250,0,weekly", "a,500,0,daily", "c,75,3,weekly", "d,1,1,daily"}),
                new String[]{"Day 1: daily $5.00 [a]", "Day 2: daily $0.01 [d]", "Day 12: weekly $2.50 [b]", "Day 15: weekly $0.75 [c]"});
        check("official 3 (no transactions)", getHeldPayouts(new String[]{"solo,10,5,2"}, new String[]{}), new String[]{});

        // Extra edge cases
        check("hold 0 still never pays on the same day", getHeldPayouts(new String[]{"m,5,5,0"}, new String[]{"a,100,5,m"}),
                new String[]{"Day 10: m $1.00 [a]"});
        check("waiting exactly holdDays is enough", getHeldPayouts(new String[]{"m,5,5,5"}, new String[]{"a,100,0,m"}),
                new String[]{"Day 5: m $1.00 [a]"});
        check("one day short waits a whole interval", getHeldPayouts(new String[]{"m,5,5,6"}, new String[]{"a,100,0,m"}),
                new String[]{"Day 10: m $1.00 [a]"});
        check("hold longer than many intervals", getHeldPayouts(new String[]{"m,1,1,100"}, new String[]{"a,100,0,m"}),
                new String[]{"Day 100: m $1.00 [a]"});
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
