import java.util.*;

/*
 * Running example used in every comment below (official example 2):
 *
 *   subscriptions = "u1,s1,1000", "u1,s2,2000"
 *   changes       = "u1,s1,s1_plus,2000,15"        (on day 15, s1 is replaced by s1_plus)
 *   pricing       = "api,3,100", "api,INF,50"      (units 1-3 cost 100 each, the rest 50 each)
 *   usage         = "u1,api,2", "u1,api,5"         (7 units in total)
 *   output        = [["u1", "4033"]]
 *
 * Every amount is kept MULTIPLIED BY 30 (a "thirtieth of a cent"), so nothing is rounded
 * until the very end: total30 / 30 = floor of the exact charge.
 */
public class SubscriptionBilling {

    public static String[][] calculateMonthlyCharges(String[] subscriptions, String[] changes,
                                                     String[] pricing, String[] usage) {
        // user -> total charge x 30.  TreeMap = output sorted by user id for free.
        TreeMap<String, Long> total30 = new TreeMap<>();

        // ---------- Part 1: every initial subscription starts on day 1 ----------
        // Input:  "u1,s1,1000"   Output: active {s1 -> "u1|1000|1"}   (USER|MONTHLY_COST|START_DAY)
        // Why:    we can't charge it yet - a change might end it early
        HashMap<String, String> active = new HashMap<>();
        for (String line : subscriptions) {
            String[] f = line.split(",");
            active.put(f[1], f[0] + "|" + f[2] + "|" + 1);
            addCharge(total30, f[0], 0);                 // make sure the user appears
        }

        // ---------- Part 2: apply changes in day order ----------
        // Input:  changes in any order
        // Output: byDay {15 -> ["u1,s1,s1_plus,2000,15"]}
        // Why:    a later change can name an id that an earlier change created
        TreeMap<Integer, List<String[]>> byDay = new TreeMap<>();
        for (String line : changes) {
            String[] f = line.split(",");
            int day = Integer.parseInt(f[4]);
            if (!byDay.containsKey(day)) {
                byDay.put(day, new ArrayList<>());
            }
            byDay.get(day).add(f);
        }
        for (int day : byDay.keySet()) {
            for (String[] f : byDay.get(day)) {
                String user = f[0];
                if (!f[1].equals("-")) {
                    // Input:  s1 (1000, from day 1) ended by a change on day 15
                    // Output: total30[u1] += 1000 * (15 - 1) = 14000
                    // Why:    the old version was active on days 1..14
                    String[] old = active.remove(f[1]).split("\\|");      // [u1, 1000, 1]
                    long oldCost = Long.parseLong(old[1]);
                    int oldStart = Integer.parseInt(old[2]);
                    addCharge(total30, user, oldCost * (day - oldStart));
                }
                // Input:  s1_plus, 2000, day 15   Output: active {s1_plus -> "u1|2000|15"}
                active.put(f[2], user + "|" + f[3] + "|" + day);
                addCharge(total30, user, 0);
            }
        }

        // Every version still active runs to the end of day 30.
        // Input:  s1_plus from day 15, s2 from day 1
        // Output: + 2000 * (31 - 15) = 32000, + 2000 * (31 - 1) = 60000
        // Why:    days start..30 inclusive = 31 - start days
        for (String version : active.values()) {
            String[] v = version.split("\\|");                  // [u1, 2000, 15]
            addCharge(total30, v[0], Long.parseLong(v[1]) * (31 - Integer.parseInt(v[2])));
        }

        // ---------- Part 3/4: usage, with marginal price tiers ----------
        // Input:  "u1,api,2", "u1,api,5"   Output: qty {"u1|api" -> 7}
        // Why:    the tier ladder applies to the TOTAL per user AND product -> composite key
        LinkedHashMap<String, Long> qty = new LinkedHashMap<>();
        for (String line : usage) {
            String[] f = line.split(",");
            String key = f[0] + "|" + f[1];
            long q = Long.parseLong(f[2]);
            if (qty.containsKey(key)) {
                q = q + qty.get(key);
            }
            qty.put(key, q);
        }

        // Input:  "api,3,100", "api,INF,50", "storage,2"
        // Output: tiers {api -> {3 -> 100}}, unlimited {api -> 50, storage -> 2}
        // Why:    TreeMap keeps the bounds sorted, even if the rows are not.
        //         Two row shapes mean "no upper limit": "api,INF,50" (Part 4) and "storage,2" (Part 3 flat price).
        HashMap<String, TreeMap<Long, Long>> tiers = new HashMap<>();
        HashMap<String, Long> unlimited = new HashMap<>();
        for (String line : pricing) {
            String[] f = line.split(",");
            if (f.length == 2) {
                unlimited.put(f[0], Long.parseLong(f[1]));        // flat: "storage,2"
            } else if (f[1].equals("INF")) {
                unlimited.put(f[0], Long.parseLong(f[2]));        // "api,INF,50"
            } else {
                if (!tiers.containsKey(f[0])) {
                    tiers.put(f[0], new TreeMap<>());
                }
                tiers.get(f[0]).put(Long.parseLong(f[1]), Long.parseLong(f[2]));   // "api,3,100"
            }
        }

        for (String key : qty.keySet()) {
            String user = key.substring(0, key.indexOf('|'));
            String product = key.substring(key.indexOf('|') + 1);
            long cents = usageCharge(qty.get(key), tiers.get(product), unlimited.get(product));
            addCharge(total30, user, cents * 30);         // x 30 to match the other amounts
        }

        // ---------- Final: floor ONCE per user ----------
        // Input:  total30[u1] = 14000 + 32000 + 60000 + 500 * 30 = 121000
        // Output: ["u1", "4033"]   (121000 / 30 = 4033.33 -> 4033)
        String[][] out = new String[total30.size()][];
        int i = 0;
        for (String user : total30.keySet()) {
            out[i] = new String[]{user, String.valueOf(total30.get(user) / 30)};
            i++;
        }
        return out;
    }

    // Input:  qty 7, tiers {3 -> 100}, unlimited 50
    // Output: 3 * 100 + 4 * 50 = 500
    // Why:    each unit is charged at the price of ITS OWN tier (marginal, like tax brackets)
    private static long usageCharge(long qty, TreeMap<Long, Long> tiers, Long unlimitedPrice) {
        long charge = 0;
        long previousBound = 0;
        if (tiers != null) {
            for (long bound : tiers.keySet()) {
                if (qty <= previousBound) {
                    break;                                   // every unit already charged
                }
                long unitsHere = Math.min(qty, bound) - previousBound;
                charge += unitsHere * tiers.get(bound);
                previousBound = bound;
            }
        }
        if (qty > previousBound) {
            charge += (qty - previousBound) * unlimitedPrice;   // the rest: unlimited tier
        }
        return charge;
    }

    // Input:  ("u1", 14000)   Output: total30[u1] grows by 14000 (starts at 0)
    private static void addCharge(TreeMap<String, Long> total30, String user, long amount30) {
        long now = 0;
        if (total30.containsKey(user)) {
            now = total30.get(user);
        }
        total30.put(user, now + amount30);
    }

    // ===== Tests (not part of the solution) =====
    static int passed = 0, failed = 0;

    static void check(String name, String[][] got, String[][] want) {
        if (Arrays.deepEquals(got, want)) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name + "\n   got:  " + Arrays.deepToString(got) + "\n   want: " + Arrays.deepToString(want));
        }
    }

    static String[] a(String... s) { return s; }

    public static void main(String[] args) {
        check("official 1 (part 1 only)", calculateMonthlyCharges(a("user_1,sub_a,1000", "user_1,sub_b,2500", "user_2,sub_c,500",
                "user_2,sub_d,3000", "user_2,sub_e,1500", "user_3,sub_f,2000"), a(), a(), a()),
                new String[][]{{"user_1", "3500"}, {"user_2", "5000"}, {"user_3", "2000"}});
        check("official 2 (change + tiers)", calculateMonthlyCharges(a("u1,s1,1000", "u1,s2,2000"), a("u1,s1,s1_plus,2000,15"),
                a("api,3,100", "api,INF,50"), a("u1,api,2", "u1,api,5")), new String[][]{{"u1", "4033"}});
        check("official 3 (floor once, not per sub)", calculateMonthlyCharges(a("u,s1,1000", "u,s2,2000"),
                a("u,s2,s2_plus,3000,29", "u,s1,s1_plus,2000,29"), a(), a()), new String[][]{{"u", "3133"}});
        check("official 4 (chained changes)", calculateMonthlyCharges(a("user_1,sub_a,1000", "user_1,sub_b,2500", "user_2,sub_c,500",
                "user_3,sub_d,2000"), a("user_1,sub_a,sub_a_plus,1500,11", "user_1,sub_a_plus,sub_a_pro,3000,21",
                "user_2,sub_c,sub_c_premium,1200,16"), a(), a()),
                new String[][]{{"user_1", "4333"}, {"user_2", "850"}, {"user_3", "2000"}});

        // Extra edge cases
        check("chain given out of order", calculateMonthlyCharges(a("u,a,3000"),
                a("u,a2,a3,3000,21", "u,a,a2,3000,11"), a(), a()), new String[][]{{"u", "3000"}});
        check("'-' adds a subscription mid-month", calculateMonthlyCharges(a(), a("u,-,x,3000,16"), a(), a()),
                new String[][]{{"u", "1500"}});
        check("usage only, flat price", calculateMonthlyCharges(a(), a(), a("p,7"), a("z,p,3")), new String[][]{{"z", "21"}});
        check("users sorted, zero-total kept", calculateMonthlyCharges(a("b,s,0", "a,t,100"), a(), a(), a()),
                new String[][]{{"a", "100"}, {"b", "0"}});
        check("tiers given unordered, three tiers", calculateMonthlyCharges(a(), a(), a("p,INF,1", "p,10,5", "p,4,9"), a("u,p,12")),
                new String[][]{{"u", String.valueOf(4 * 9 + 6 * 5 + 2 * 1)}});
        check("usage exactly on a bound", calculateMonthlyCharges(a(), a(), a("p,4,9", "p,INF,1"), a("u,p,4")),
                new String[][]{{"u", "36"}});
        check("tier ladder per user, not shared", calculateMonthlyCharges(a(), a(), a("p,2,10", "p,INF,1"), a("u,p,2", "v,p,2")),
                new String[][]{{"u", "20"}, {"v", "20"}});
        check("change on day 30", calculateMonthlyCharges(a("u,s,3000"), a("u,s,t,6000,30"), a(), a()),
                new String[][]{{"u", "3100"}});
        check("official 5 (flat row + INF tier)", calculateMonthlyCharges(a(), a(), a("storage,2", "api,2,100", "api,INF,40"),
                a("u1,storage,10", "u1,api,3", "u2,api,1")), new String[][]{{"u1", "260"}, {"u2", "100"}});
        check("nothing at all", calculateMonthlyCharges(a(), a(), a(), a()), new String[][]{});
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
