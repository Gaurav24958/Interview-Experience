import java.util.*;

/*
 * Running example used in every comment below (official example 3, which uses all three parts):
 *
 *   logs   = "10,merchant1,500,6", "16,merchant2,500,6", "45,merchant1,200,1", "45,merchant2,200,1"
 *   output = "10,TRIGGER,merchant1,500", "16,TRIGGER,merchant2,500", "45,RESOLVE,merchant1,500"
 *
 * Alert rule (Parts 1 + 2), in the window [T-29, T] for one merchant and one error code:
 *   failures >= 5   AND   failures > 1% of that merchant's 200s   (failures * 100 > successes)
 */
public class IncidentMonitor {

    public static String[] detectIncidents(String[] logs) {
        // merchant -> every log row of that merchant, in time order.
        // Why: to look at the last 30 seconds we need the rows, not a running total
        HashMap<String, List<String[]>> history = new HashMap<>();
        // merchant -> the error codes it has ever had (TreeSet = checked in code order)
        HashMap<String, TreeSet<String>> errorCodes = new HashMap<>();
        // "merchant|code" pairs whose alert is currently active
        // Why: the alert belongs to a PAIR -> composite key
        HashSet<String> active = new HashSet<>();

        List<String> output = new ArrayList<>();
        // events at the current timestamp, sorted: key "merchant code type" -> event text
        TreeMap<String, String> pending = new TreeMap<>();
        long pendingTime = Long.MIN_VALUE;

        for (String line : logs) {
            String[] f = line.split(",");
            long t = Long.parseLong(f[0]);
            String merchant = f[1];
            String code = f[2];

            // A new timestamp: the previous one's events are complete -> flush them in order.
            if (t != pendingTime) {
                output.addAll(pending.values());
                pending.clear();
                pendingTime = t;
            }

            // Input:  "10,merchant1,500,6"
            // Output: history {merchant1 -> [[10,merchant1,500,6]]}, errorCodes {merchant1 -> [500]}
            if (!history.containsKey(merchant)) {
                history.put(merchant, new ArrayList<>());
                errorCodes.put(merchant, new TreeSet<>());
            }
            history.get(merchant).add(f);
            if (!code.equals("200")) {
                errorCodes.get(merchant).add(code);
            }

            // Re-check EVERY error code of THIS merchant (a 200 can resolve, an expired row can too).
            for (String errorCode : errorCodes.get(merchant)) {
                boolean bad = meetsTrigger(history.get(merchant), errorCode, t);
                String pair = merchant + "|" + errorCode;
                // Input:  t=10, merchant1/500: 6 failures, 0 successes -> bad, not active
                // Output: TRIGGER at 10
                if (bad && !active.contains(pair)) {
                    active.add(pair);
                    pending.put(merchant + " " + errorCode + " TRIGGER", t + ",TRIGGER," + merchant + "," + errorCode);
                }
                // Input:  t=45, merchant1/500: window [16,45] has 0 failures -> not bad, active
                // Output: RESOLVE at 45
                if (!bad && active.contains(pair)) {
                    active.remove(pair);
                    pending.put(merchant + " " + errorCode + " RESOLVE", t + ",RESOLVE," + merchant + "," + errorCode);
                }
            }
        }
        output.addAll(pending.values());
        return output.toArray(new String[0]);
    }

    // Input:  merchant2's rows, code 500, t = 45   (window [16, 45])
    // Output: failures 6, successes 1 -> 6 >= 5 and 600 > 1 -> true
    // Why:    "more than 1%" written with whole numbers: failures * 100 > successes
    private static boolean meetsTrigger(List<String[]> rows, String code, long t) {
        long failures = 0;
        long successes = 0;
        for (String[] r : rows) {
            long time = Long.parseLong(r[0]);
            if (time < t - 29 || time > t) {
                continue;                                   // outside [t-29, t]
            }
            long count = Long.parseLong(r[3]);
            if (r[2].equals(code)) {
                failures += count;
            } else if (r[2].equals("200")) {
                successes += count;
            }
        }
        return failures >= 5 && failures * 100 > successes;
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
        check("official 1 (part 1)", detectIncidents(new String[]{"10,merchant1,500,2", "10,merchant2,500,1", "15,merchant1,500,2",
                "20,merchant1,500,1", "20,merchant2,500,4"}), new String[]{"20,TRIGGER,merchant1,500", "20,TRIGGER,merchant2,500"});
        check("official 2 (1% rule)", detectIncidents(new String[]{"10,merchant1,200,600", "12,merchant1,500,6",
                "15,merchant2,200,599", "16,merchant2,500,6"}), new String[]{"16,TRIGGER,merchant2,500"});
        check("official 3 (resolve)", detectIncidents(new String[]{"10,merchant1,500,6", "16,merchant2,500,6",
                "45,merchant1,200,1", "45,merchant2,200,1"}),
                new String[]{"10,TRIGGER,merchant1,500", "16,TRIGGER,merchant2,500", "45,RESOLVE,merchant1,500"});

        // Extra edge cases
        check("no duplicate trigger while active", detectIncidents(new String[]{"1,m,500,5", "2,m,500,5"}),
                new String[]{"1,TRIGGER,m,500"});
        check("window edge: T-29 still counts", detectIncidents(new String[]{"1,m,500,4", "30,m,500,1"}),
                new String[]{"30,TRIGGER,m,500"});
        check("window edge: T-30 does not", detectIncidents(new String[]{"1,m,500,4", "31,m,500,1"}), new String[]{});
        check("two codes, one merchant, sorted by code", detectIncidents(new String[]{"5,m,503,5", "5,m,404,5"}),
                new String[]{"5,TRIGGER,m,404", "5,TRIGGER,m,503"});
        check("same second: merchants sorted", detectIncidents(new String[]{"5,zeta,500,5", "5,alpha,500,5"}),
                new String[]{"5,TRIGGER,alpha,500", "5,TRIGGER,zeta,500"});
        check("a 200 can resolve (impact drops)", detectIncidents(new String[]{"1,m,500,5", "2,m,200,1000"}),
                new String[]{"1,TRIGGER,m,500", "2,RESOLVE,m,500"});
        check("re-trigger after resolve", detectIncidents(new String[]{"1,m,500,5", "40,m,200,1", "45,m,500,5"}),
                new String[]{"1,TRIGGER,m,500", "40,RESOLVE,m,500", "45,TRIGGER,m,500"});
        check("still bad at a later log -> stays active", detectIncidents(new String[]{"1,m,500,5", "40,m,500,5"}),
                new String[]{"1,TRIGGER,m,500"});
        check("other merchant's log doesn't resolve", detectIncidents(new String[]{"1,m,500,5", "40,other,200,1"}),
                new String[]{"1,TRIGGER,m,500"});
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
