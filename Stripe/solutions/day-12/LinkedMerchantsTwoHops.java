import java.util.*;

/*
 * Running example used in every comment below (official example 2):
 *
 *   merchants = "a|root@x.com|Root", "b|root@x.com|Blue", "c|c@x.com|Root",
 *               "d|root@x.com|Root", "e|c@x.com|Blue"
 *   target    = "a"
 *   output    = "b|1|50", "c|1|50", "d|1|100", "e|2|50"
 *
 * Edge confidence: 100 if email AND name match, 50 if exactly one matches, no edge otherwise.
 * Path confidence = the weakest edge on it (minimum).
 */
public class LinkedMerchantsTwoHops {

    public static String[] linkedMerchantsWithinTwoHops(String[] merchants, String targetMerchantId) {
        // Step 1: id -> [email, name], keeping input order for the loops
        // Input:  "b|root@x.com|Blue"   Output: records {b -> [root@x.com, Blue]}
        // Why:    split("\\|") - a plain "|" means OR in a regex, so it must be escaped
        LinkedHashMap<String, String[]> records = new LinkedHashMap<>();
        for (String m : merchants) {
            String[] f = m.split("\\|");
            records.put(f[0], new String[]{f[1], f[2]});
        }

        // best: merchant -> {hops, confidence} of the best path so far.
        // TreeMap = output already sorted by merchant id.
        TreeMap<String, int[]> best = new TreeMap<>();

        // Step 2: one hop - direct edges from the target
        // Input:  a vs d: email and name match   Output: best {d -> [1, 100]}
        // Input:  a vs b: only email matches      Output: best {b -> [1, 50]}
        List<String> direct = new ArrayList<>();
        for (String id : records.keySet()) {
            if (id.equals(targetMerchantId)) {
                continue;
            }
            int c = confidence(records.get(targetMerchantId), records.get(id));
            if (c > 0) {
                best.put(id, new int[]{1, c});
                direct.add(id);
            }
        }

        // Step 3: two hops - target -> m -> x
        // Input:  a -b-> e: edge a-b 50, edge b-e 50 (name Blue)   Output: path 50, hops 2
        // Why:    keep the HIGHER confidence; on a tie keep the existing one (it has hops <= 2)
        for (String m : direct) {
            int first = best.get(m)[1];
            for (String x : records.keySet()) {
                if (x.equals(targetMerchantId) || x.equals(m)) {
                    continue;
                }
                int second = confidence(records.get(m), records.get(x));
                if (second == 0) {
                    continue;
                }
                int pathConfidence = Math.min(first, second);
                if (!best.containsKey(x) || pathConfidence > best.get(x)[1]) {
                    best.put(x, new int[]{2, pathConfidence});
                }
            }
        }

        // Step 4: "id|hops|confidence", sorted by id (TreeMap)
        List<String> out = new ArrayList<>();
        for (String id : best.keySet()) {
            out.add(id + "|" + best.get(id)[0] + "|" + best.get(id)[1]);
        }
        return out.toArray(new String[0]);
    }

    // Input:  [root@x.com, Root] vs [root@x.com, Blue]   Output: 50 (only the email matches)
    private static int confidence(String[] p, String[] q) {
        boolean email = p[0].equals(q[0]);
        boolean name = p[1].equals(q[1]);
        if (email && name) {
            return 100;
        }
        if (email || name) {
            return 50;
        }
        return 0;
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
        check("official 1", linkedMerchantsWithinTwoHops(new String[]{"a|x@shop.com|North", "b|x@shop.com|East", "c|y@shop.com|East",
                "d|x@shop.com|North", "e|z@shop.com|West"}, "a"), new String[]{"b|1|50", "c|2|50", "d|1|100"});
        check("official 2", linkedMerchantsWithinTwoHops(new String[]{"a|root@x.com|Root", "b|root@x.com|Blue", "c|c@x.com|Root",
                "d|root@x.com|Root", "e|c@x.com|Blue"}, "a"), new String[]{"b|1|50", "c|1|50", "d|1|100", "e|2|50"});

        // Extra edge cases
        check("direct edges kept when a two-hop path is no better", linkedMerchantsWithinTwoHops(new String[]{"t|e1|N1", "m|e1|N1", "x|e1|N2", "y|e2|N1"}, "t"),
                new String[]{"m|1|100", "x|1|50", "y|1|50"});
        check("a two-hop path can never beat a direct one", linkedMerchantsWithinTwoHops(new String[]{"t|e1|N1", "m|e1|N1", "x|e9|N1"}, "t"),
                new String[]{"m|1|100", "x|1|50"});
        check("three hops away is not included", linkedMerchantsWithinTwoHops(new String[]{"t|e1|N1", "a|e1|A", "b|e2|A", "c|e2|C"}, "t"),
                new String[]{"a|1|50", "b|2|50"});
        check("alone", linkedMerchantsWithinTwoHops(new String[]{"t|e|n", "u|f|m"}, "t"), new String[]{});
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
