import java.util.*;

/*
 * Running example used in every comment below (official example 1):
 *
 *   merchants = [m1, email a@x, country US, phone 111]   <- target
 *               [m2, email a@x, country US, phone 999]
 *               [m3, email z@x, country US, phone 111]
 *               [m4, email a@x, country CA, phone 111]
 *               [m5, email z@x, country CA]
 *   weights   = "email|5", "phone|3", "country|2"
 *   output    = "m4|8", "m2|7", "m3|5"      (highest score first; ties by id)
 */
public class RankLinkedMerchants {

    public static String[] rankLinkedMerchants(String[][] merchants, String[] attributeWeights, String targetMerchantId) {
        // Step 1: attribute -> weight
        // Input:  "email|5"   Output: weight {email -> 5, phone -> 3, country -> 2}
        HashMap<String, Long> weight = new HashMap<>();
        for (String w : attributeWeights) {
            String[] f = w.split("\\|");
            weight.put(f[0], Long.parseLong(f[1]));
        }

        // Step 2: the target's attributes as a map
        // Input:  [m1, email, a@x, country, US, phone, 111]
        // Output: targetAttrs {email -> a@x, country -> US, phone -> 111}
        // Why:    the row is "id, name, value, name, value, ..." -> names at odd positions
        HashMap<String, String> targetAttrs = new HashMap<>();
        for (String[] row : merchants) {
            if (row[0].equals(targetMerchantId)) {
                for (int i = 1; i + 1 < row.length; i += 2) {
                    targetAttrs.put(row[i], row[i + 1]);
                }
            }
        }

        // Step 3: score every other merchant; group ids by score
        // Input:  m4 matches email (5) and phone (3)   Output: byScore {8 -> [m4]}
        // Why:    TreeMap<score, TreeSet<id>> sorts by score, and ids inside one score,
        //         with no comparator: read the scores backwards for "highest first"
        TreeMap<Long, TreeSet<String>> byScore = new TreeMap<>();
        for (String[] row : merchants) {
            if (row[0].equals(targetMerchantId)) {
                continue;
            }
            long score = 0;
            for (int i = 1; i + 1 < row.length; i += 2) {
                String name = row[i];
                String value = row[i + 1];
                if (value.equals(targetAttrs.get(name)) && weight.containsKey(name)) {
                    score += weight.get(name);         // same name AND same value
                }
            }
            if (score > 0) {                           // linked only if the score is positive
                if (!byScore.containsKey(score)) {
                    byScore.put(score, new TreeSet<>());
                }
                byScore.get(score).add(row[0]);
            }
        }

        // Step 4: highest score first, ids ascending inside a score
        // Output: "m4|8", "m2|7", "m3|5"
        List<String> out = new ArrayList<>();
        for (long score : byScore.descendingKeySet()) {
            for (String id : byScore.get(score)) {
                out.add(id + "|" + score);
            }
        }
        return out.toArray(new String[0]);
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
        check("official 1", rankLinkedMerchants(new String[][]{{"m1", "email", "a@x", "country", "US", "phone", "111"},
                {"m2", "email", "a@x", "country", "US", "phone", "999"}, {"m3", "email", "z@x", "country", "US", "phone", "111"},
                {"m4", "email", "a@x", "country", "CA", "phone", "111"}, {"m5", "email", "z@x", "country", "CA"}},
                new String[]{"email|5", "phone|3", "country|2"}, "m1"), new String[]{"m4|8", "m2|7", "m3|5"});
        check("official 2 (tie by id, zero weight)", rankLinkedMerchants(new String[][]{{"target", "email", "root@x", "note", "same"},
                {"b", "email", "root@x"}, {"a", "email", "root@x"}, {"c", "note", "same"}},
                new String[]{"email|4", "note|0"}, "target"), new String[]{"a|4", "b|4"});
        check("official 3 (alone)", rankLinkedMerchants(new String[][]{{"solo", "region", "west"}}, new String[]{"region|10"}, "solo"),
                new String[]{});

        // Extra edge cases
        check("same value under a different name doesn't count", rankLinkedMerchants(new String[][]{{"t", "email", "x"},
                {"u", "phone", "x"}}, new String[]{"email|5", "phone|5"}, "t"), new String[]{});
        check("unweighted attribute contributes 0", rankLinkedMerchants(new String[][]{{"t", "city", "Dublin"},
                {"u", "city", "Dublin"}}, new String[]{"email|5"}, "t"), new String[]{});
        check("attributes in a different order still match", rankLinkedMerchants(new String[][]{{"t", "email", "x", "phone", "1"},
                {"u", "phone", "1", "email", "x"}}, new String[]{"email|5", "phone|3"}, "t"), new String[]{"u|8"});
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
