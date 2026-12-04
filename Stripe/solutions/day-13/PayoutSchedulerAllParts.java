import java.util.*;

/*
 * Merchant Payout Scheduler, Parts 1-3 in ONE file.
 *
 * HOW TO BUILD IT IN THE INTERVIEW: each list below is exactly the NEW code to type for that part.
 * In the code, new lines end with  // [P3] NEW ; "CHANGE" = edit a line you already have.
 *
 * PART 1  one schedule: payout days interval, 2*interval, ... ; paid on the first payout day
 *         STRICTLY after the transaction day.  Output "Day 7: $1000.49 [txn_1, txn_2, txn_3]"
 *   - the whole getPayouts(...) method + helper dollars(...)
 *
 * PART 2  every merchant has "name,firstPayoutDay,interval"; one line per (day, merchant)
 *   + new method getMerchantPayouts(merchants, transactions) - copy Part 1's loop, then:
 *   + schedule map  merchant -> {first, interval, hold}   (hold is 0 for now)
 *   + String merchant = f[3];   long[] s = schedule.get(merchant);
 *   ~ CHANGE  payoutDay = (day / payoutInterval + 1) * payoutInterval;
 *         to  long payoutDay = nextPayoutAfter(day, s);
 *   ~ CHANGE  TreeMap<Long, Long>  ->  TreeMap<Long, TreeMap<String, Long>>   (same for ids)
 *             and add the merchantTotal / containsKey lines for the inner map
 *   ~ CHANGE  output loop: one inner loop over merchants, merchant name in the line
 *   + helper nextPayoutAfter(...)
 *
 * PART 3  merchants get a 4th field holdDays
 *   + long hold = 0;  if (f.length > 3) { hold = Long.parseLong(f[3]); }
 *   + long wait = Math.max(s[2], 1);
 *   ~ CHANGE  long payoutDay = nextPayoutAfter(day, s);
 *         to  long payoutDay = nextPayoutAfter(day + wait - 1, s);
 */
public class PayoutSchedulerAllParts {

    // ======================= PART 1 =======================
    public static String[] getPayouts(String[] transactions, int payoutInterval) {
        // payout day -> total cents, payout day -> ids. TreeMap = days come out sorted.
        TreeMap<Long, Long> totals = new TreeMap<>();
        TreeMap<Long, List<String>> ids = new TreeMap<>();

        for (String line : transactions) {
            String[] f = line.split(",");
            String id = f[0];
            long amount = Long.parseLong(f[1]);
            long day = Long.parseLong(f[2]);

            // First payout day strictly after `day`: day 0..6 -> 7, day 7 -> 14
            long payoutDay = (day / payoutInterval + 1) * payoutInterval;

            if (!totals.containsKey(payoutDay)) {
                totals.put(payoutDay, 0L);
                ids.put(payoutDay, new ArrayList<>());
            }
            totals.put(payoutDay, totals.get(payoutDay) + amount);
            ids.get(payoutDay).add(id);
        }

        // Only days that got a transaction are in the map, so empty payouts never print
        List<String> out = new ArrayList<>();
        for (long payoutDay : totals.keySet()) {
            out.add("Day " + payoutDay + ": " + dollars(totals.get(payoutDay))
                    + " [" + String.join(", ", ids.get(payoutDay)) + "]");
        }
        return out.toArray(new String[0]);
    }

    // ============ PARTS 2-3 (Part 2 = untagged lines) ============
    public static String[] getMerchantPayouts(String[] merchants, String[] transactions) {

        // merchant -> {first payout day, interval, hold days}
        // "acme,7,7" -> [7, 7, 0]      [P3] "acme,7,7,3" -> [7, 7, 3]
        HashMap<String, long[]> schedule = new HashMap<>();
        for (String m : merchants) {
            String[] f = m.split(",");
            long hold = 0;                                   // [P3] NEW
            if (f.length > 3) {                              // [P3] NEW
                hold = Long.parseLong(f[3]);                 // [P3] NEW
            }                                                // [P3] NEW
            schedule.put(f[0], new long[]{Long.parseLong(f[1]), Long.parseLong(f[2]), hold});
        }

        // payout day -> (merchant -> total) and (merchant -> ids)
        // TreeMap inside TreeMap = sorted by day, then by merchant name, for free
        TreeMap<Long, TreeMap<String, Long>> totals = new TreeMap<>();
        TreeMap<Long, TreeMap<String, List<String>>> ids = new TreeMap<>();

        for (String t : transactions) {
            String[] f = t.split(",");
            long amount = Long.parseLong(f[1]);
            long day = Long.parseLong(f[2]);
            String merchant = f[3];
            long[] s = schedule.get(merchant);

            // Part 2:          long payoutDay = nextPayoutAfter(day, s);
            // [P3] CHANGE it to the 2 lines below:
            // "first payout ON or after day + hold" = "first payout AFTER day + hold - 1";
            // hold 0 still waits at least 1 day, so with hold 0 this is exactly Part 2.
            long wait = Math.max(s[2], 1);                                // [P3] NEW
            long payoutDay = nextPayoutAfter(day + wait - 1, s);          // [P3] CHANGED

            if (!totals.containsKey(payoutDay)) {
                totals.put(payoutDay, new TreeMap<>());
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

        // One line per (day, merchant): "Day 14: acme $9.00 [t2, t5]"
        List<String> out = new ArrayList<>();
        for (long day : totals.keySet()) {
            for (String merchant : totals.get(day).keySet()) {
                out.add("Day " + day + ": " + merchant + " " + dollars(totals.get(day).get(merchant))
                        + " [" + String.join(", ", ids.get(day).get(merchant)) + "]");
            }
        }
        return out.toArray(new String[0]);
    }

    // [P2] NEW helper: the merchant's first payout day STRICTLY after `day`.   s = {first, interval, hold}
    //   day 2, acme [7, 7]  -> 7 (before the first payout)
    //   day 7  -> (7 - 7) / 7 + 1 = 1 payout done -> 7 + 1 * 7 = 14
    private static long nextPayoutAfter(long day, long[] s) {
        long first = s[0];
        long interval = s[1];
        if (day < first) {
            return first;
        }
        long payoutsDone = (day - first) / interval + 1;
        return first + payoutsDone * interval;
    }

    // 100049 cents -> "$1000.49"   (%02d pads the cents: 5 -> "05")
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
        check("Part 1 official", getPayouts(new String[]{"txn_1,10050,1", "txn_2,39999,2", "txn_3,50000,4", "txn_4,29995,7",
                "txn_5,24999,9", "txn_6,8050,15", "txn_7,15001,29"}, 7),
                new String[]{"Day 7: $1000.49 [txn_1, txn_2, txn_3]", "Day 14: $549.94 [txn_4, txn_5]",
                        "Day 21: $80.50 [txn_6]", "Day 35: $150.01 [txn_7]"});
        check("Part 2 official", getMerchantPayouts(new String[]{"cove,14,100", "acme,7,7", "bolt,5,10"},
                new String[]{"t1,1250,2,acme", "t2,800,7,acme", "t3,4000,4,bolt", "t4,999,5,bolt", "t5,100,13,acme",
                        "t6,50,13,bolt", "t7,1,10,cove"}),
                new String[]{"Day 5: bolt $40.00 [t3]", "Day 7: acme $12.50 [t1]", "Day 14: acme $9.00 [t2, t5]",
                        "Day 14: cove $0.01 [t7]", "Day 15: bolt $10.49 [t4, t6]"});
        check("Part 3 official 1", getMerchantPayouts(new String[]{"cove,14,100,1", "acme,7,7,3", "bolt,5,10,0"},
                new String[]{"t1,1250,2,acme", "t2,800,5,acme", "t3,4000,4,bolt", "t4,999,5,bolt", "t5,100,11,acme",
                        "t6,50,13,bolt", "t7,1,10,cove"}),
                new String[]{"Day 5: bolt $40.00 [t3]", "Day 7: acme $12.50 [t1]", "Day 14: acme $9.00 [t2, t5]",
                        "Day 14: cove $0.01 [t7]", "Day 15: bolt $10.49 [t4, t6]"});
        check("Part 3 official 2", getMerchantPayouts(new String[]{"weekly,3,3,10", "daily,1,1,0"},
                new String[]{"b,250,0,weekly", "a,500,0,daily", "c,75,3,weekly", "d,1,1,daily"}),
                new String[]{"Day 1: daily $5.00 [a]", "Day 2: daily $0.01 [d]", "Day 12: weekly $2.50 [b]", "Day 15: weekly $0.75 [c]"});
        check("Part 3: one day short waits a whole interval", getMerchantPayouts(new String[]{"m,5,5,6"}, new String[]{"a,100,0,m"}),
                new String[]{"Day 10: m $1.00 [a]"});
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
