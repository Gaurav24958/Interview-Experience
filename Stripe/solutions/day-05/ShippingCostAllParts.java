import java.util.*;

/*
 * Shipping Cost Calculator, Parts 1-3 in ONE file.
 * Trick: turn every rule into the same 4 fields {type, min, max, cost}; one pricing loop then
 * handles all three parts.
 *
 * HOW TO BUILD IT IN THE INTERVIEW: each list below is exactly the NEW code to type for that part.
 * In the code, new blocks sit between  // ===== [P2] NEW ===== ... // ===== end [P2] =====  markers,
 * single new lines end with  // [P3] NEW ; "CHANGE" = edit a line you already have.
 *
 * PART 1  rule "US,mouse,550": price per unit                 (write every untagged line)
 *   - tiers map product -> TreeMap(min -> tier), only rules for this country
 *   - the 3-field rule  ->  tier {"incremental", "0", "*", cost}
 *   - loop items, loop tiers; max is always "*" so finalq = remaining; total += amount * finalq
 *
 * PART 2  rule "US,laptop,0,2,1000": volume tiers [min, max)
 *   + else if (currule.length == 5) { tier = {"incremental", min, max, cost}; }
 *   + else branch of the max check: finalq = Math.min(remaining, max - min);
 *
 * PART 3  rule "US,laptop,fixed,0,2,1000": fixed tiers charge once
 *   + else { tier = {type, min, max, cost}; }          the 6-field rule
 *   ~ CHANGE  total += amount * finalq;
 *         to  if (type.equals("fixed")) { if (finalq > 0) total += amount; } else { total += amount * finalq; }
 *
 * Example (official Part 3, US): items "mouse,20", "laptop,5"
 *   mouse  [0,*) incremental 550        -> 20 x 550 = 11000
 *   laptop [0,2) fixed 1000             -> 1000 once (2 units enter), remaining 3
 *          [3,*) incremental 900        -> 3 x 900 = 2700                total 14700
 */
public class ShippingCostAllParts {

    public static int calculateShippingCost(String country, String[] items, String[] rules) {
        int total = 0;

        // ---------- Step 1: product -> (minQuantity -> {type, min, max, cost}), only this country ----------
        // TreeMap keeps each product's tiers sorted by minQuantity, even if the rules are shuffled
        Map<String, TreeMap<Integer, String[]>> tiers = new HashMap<>();

        for (int i = 0; i < rules.length; i++) {
            String[] currule = rules[i].split(",", -1);
            String destinationCountry = currule[0];
            String product = currule[1];

            String[] tier;
            if (currule.length == 3) {
                // Part 1: "US,mouse,550" -> one tier covering everything
                tier = new String[]{"incremental", "0", "*", currule[2]};
            // ===== [P2] NEW =====
            } else if (currule.length == 5) {
                // "US,laptop,0,2,1000"
                tier = new String[]{"incremental", currule[2], currule[3], currule[4]};
            // ===== end [P2] =====
            // ===== [P3] NEW =====
            } else {
                // "US,laptop,fixed,0,2,1000"
                tier = new String[]{currule[2], currule[3], currule[4], currule[5]};
            // ===== end [P3] =====
            }
            int minQuantity = Integer.parseInt(tier[1]);

            if (country.equals(destinationCountry)) {
                if (!tiers.containsKey(product)) {
                    tiers.put(product, new TreeMap<>());
                }
                tiers.get(product).put(minQuantity, tier);
            }
        }

        // ---------- Step 2: walk each item's tiers from lowest to highest ----------
        for (int i = 0; i < items.length; i++) {
            String[] curr = items[i].split(",", -1);
            String product = curr[0];
            int remaining = Integer.parseInt(curr[1]);

            for (String[] tier : tiers.get(product).values()) {
                if (remaining == 0) {
                    break;                                   // every unit is priced
                }
                String type = tier[0];
                int minQuantity = Integer.parseInt(tier[1]);
                String maxQuantity = tier[2];
                int amount = Integer.parseInt(tier[3]);

                // how many units go into this tier
                int finalq;
                if (maxQuantity.equals("*")) {
                    finalq = remaining;                      // no upper limit: everything left (Part 1 always lands here)
                // ===== [P2] NEW: a tier with a real max takes only what fits AND what's left =====
                } else {
                    int maxxxQ = Integer.parseInt(maxQuantity);
                    finalq = Math.min(remaining, maxxxQ - minQuantity);
                // ===== end [P2] =====
                }

                // how this tier charges
                // Part 1-2:          total += amount * finalq;
                // [P3] CHANGE it to: fixed = one flat fee, only if a unit entered
                if (type.equals("fixed")) {                  // [P3] NEW
                    if (finalq > 0) {                        // [P3] NEW
                        total += amount;                     // [P3] NEW
                    }                                        // [P3] NEW
                } else {                                     // [P3] NEW
                    total += amount * finalq;                // per unit (Parts 1 and 2)
                }                                            // [P3] NEW
                remaining -= finalq;
            }
        }
        return total;
    }

    // ===== Tests (not part of the solution) =====
    static int passed = 0, failed = 0;

    static void check(String name, int got, int want) {
        if (got == want) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name + "  got " + got + ", want " + want);
        }
    }

    public static void main(String[] args) {
        String[] items = {"mouse,20", "laptop,5"};
        String[] p1 = {"US,mouse,550", "US,laptop,1000", "CA,mouse,750", "CA,laptop,1100"};
        check("Part 1 official US", calculateShippingCost("US", items, p1), 16000);
        check("Part 1 official CA", calculateShippingCost("CA", items, p1), 20500);
        String[] p2 = {"US,mouse,0,*,550", "US,laptop,0,2,1000", "US,laptop,3,*,900",
                "CA,mouse,0,*,750", "CA,laptop,0,2,1100", "CA,laptop,3,*,1000"};
        check("Part 2 official US", calculateShippingCost("US", items, p2), 15700);
        check("Part 2 official CA", calculateShippingCost("CA", items, p2), 20200);
        String[] p3 = {"US,mouse,incremental,0,*,550", "US,laptop,fixed,0,2,1000", "US,laptop,incremental,3,*,900",
                "CA,mouse,incremental,0,*,750", "CA,laptop,fixed,0,2,1100", "CA,laptop,incremental,3,*,1000"};
        check("Part 3 official US", calculateShippingCost("US", items, p3), 14700);
        check("Part 3 official CA", calculateShippingCost("CA", items, p3), 19100);
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
