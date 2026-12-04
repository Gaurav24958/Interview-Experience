import java.util.*;

/*
 * Running example used in every comment below (official examples 1 and 2):
 *
 *   merchants (in input order):
 *     m8: companyName Acme,  email x, phone q
 *     m1: companyName Acme,  email e, phone p      <- target
 *     m2: companyName Beta,  email e, phone r
 *     m6: companyName Acme,  email e, phone s
 *     m4: companyName Delta, email y, phone p
 *     m3: companyName Beta,  email y, phone r
 *   weights = {companyName 3, email 5, phone 2}, threshold 5
 *   part 1 -> [m8, m2, m6, m4]     (shares ANY field with m1)
 *   part 2 -> [m2, m6]             (scores: m8 3, m2 5, m6 8, m4 2, m3 0 -> keep >= 5)
 *
 * The interview gave native dictionaries; here they are Map<String, String>.
 * (FastPrep wraps them in JSON and supplies a decoder - that part is scaffolding, not the problem.)
 */
public class MerchantMatching {

    static final String[] FIELDS = {"companyName", "email", "phone"};

    public static List<String> matchMerchantIds(List<Map<String, String>> merchants, String targetMerchantId,
                                                Map<String, Integer> weights, int threshold, int part) {
        // Step 1: find the target dictionary
        // Input:  "m1"   Output: target = {merchantID m1, companyName Acme, email e, phone p}
        Map<String, String> target = null;
        for (Map<String, String> m : merchants) {
            if (m.get("merchantID").equals(targetMerchantId)) {
                target = m;
            }
        }

        // Step 2: compare every other merchant with the target, in input order
        // Input:  m6 vs m1: companyName and email match
        // Output: part 1 -> matches; part 2 -> score 3 + 5 = 8 >= 5 -> matches
        List<String> out = new ArrayList<>();
        for (Map<String, String> m : merchants) {
            if (m.get("merchantID").equals(targetMerchantId)) {
                continue;                                  // never match the target itself
            }
            int sharedFields = 0;
            int score = 0;
            for (String field : FIELDS) {
                if (m.get(field).equals(target.get(field))) {   // same field, exact, case-sensitive
                    sharedFields++;
                    score += weights.get(field);
                }
            }
            if (part == 1 && sharedFields > 0) {
                out.add(m.get("merchantID"));
            }
            if (part == 2 && score >= threshold) {
                out.add(m.get("merchantID"));
            }
        }
        return out;
    }

    // ===== Tests (not part of the solution) =====
    static int passed = 0, failed = 0;

    static void check(String name, Object got, Object want) {
        if (got.equals(want)) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name + "\n   got:  " + got + "\n   want: " + want);
        }
    }

    static Map<String, String> m(String id, String c, String e, String p) {
        Map<String, String> d = new HashMap<>();
        d.put("merchantID", id);
        d.put("companyName", c);
        d.put("email", e);
        d.put("phone", p);
        return d;
    }

    public static void main(String[] args) {
        List<Map<String, String>> ms = List.of(m("m8", "Acme", "x", "q"), m("m1", "Acme", "e", "p"), m("m2", "Beta", "e", "r"),
                m("m6", "Acme", "e", "s"), m("m4", "Delta", "y", "p"), m("m3", "Beta", "y", "r"));
        Map<String, Integer> w = Map.of("companyName", 3, "email", 5, "phone", 2);
        check("official 1 (part 1)", matchMerchantIds(ms, "m1", w, 5, 1), List.of("m8", "m2", "m6", "m4"));
        check("official 2 (part 2)", matchMerchantIds(ms, "m1", w, 5, 2), List.of("m2", "m6"));
        check("official 3 (threshold too high)", matchMerchantIds(ms, "m1", w, 9, 2), List.of());

        // Extra edge cases
        check("case-sensitive", matchMerchantIds(List.of(m("t", "Acme", "e", "p"), m("u", "acme", "E", "P")), "t", w, 1, 1), List.of());
        check("value in a different field doesn't count", matchMerchantIds(List.of(m("t", "x", "y", "z"), m("u", "y", "z", "x")), "t", w, 1, 1),
                List.of());
        check("part 2 equal to threshold counts", matchMerchantIds(List.of(m("t", "A", "e", "p"), m("u", "A", "f", "p")), "t", w, 5, 2),
                List.of("u"));
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
