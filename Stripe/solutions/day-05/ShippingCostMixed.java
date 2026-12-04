import java.util.*;

/*
 * Running example used in every comment below (official example 1):
 *
 *   country = "US"
 *   items   = "mouse,20", "laptop,5"
 *   rules   = "US,mouse,incremental,0,*,550", "US,laptop,fixed,0,2,1000", "US,laptop,incremental,3,*,900",
 *             "CA,mouse,incremental,0,*,750", "CA,laptop,fixed,0,2,1100", "CA,laptop,incremental,3,*,1000"
 *   output  = 14700   (mice 20 x 550 = 11000; laptops 1000 flat + 3 x 900 = 3700)
 *
 * Same code as Part 2. Two changes: the new "type" column moves min/max/cost one place right,
 * and a "fixed" tier charges its cost ONCE instead of per unit.
 */
public class ShippingCostMixed {

    public static int calculateMixedShippingCost(String country, String[] items, String[] rules) {
        int total = 0;

        // ---------- Step 1: Parsing Rules: product -> (minQuantity -> rule), only for this country ----------
        // Input:  "US,laptop,fixed,0,2,1000", "US,laptop,incremental,3,*,900", ...
        // Output: tiers {mouse  -> {0 -> [US,mouse,incremental,0,*,550]},
        //                laptop -> {0 -> [US,laptop,fixed,0,2,1000], 3 -> [US,laptop,incremental,3,*,900]}}
        // Why:    same as Part 2, but minQuantity is now column 3 (column 2 is the type)
        Map<String, TreeMap<Integer, String[]>> tiers = new HashMap<>();

        for (int i = 0; i < rules.length; i++) {
            String[] currule = rules[i].split(",", -1);
            String destinationCountry = currule[0];
            String product = currule[1];
            int minQuantity = Integer.parseInt(currule[3]);

            if (country.equals(destinationCountry)) {
                if (!tiers.containsKey(product)) {
                    tiers.put(product, new TreeMap<>());
                }
                tiers.get(product).put(minQuantity, currule);
            }
        }

        // ---------- Step 2: Pricing items: walk each item's tiers from lowest to highest ----------
        // Input:  "laptop,5" with tiers [0,2) fixed 1000 and [3,*) incremental 900
        // Output: [0,2) fixed:       min(5, 2) = 2 units enter -> 1000 once, remaining 3
        //         [3,*) incremental: all 3 units -> 3 x 900 = 2700, remaining 0       laptop total 3700
        // Why:    the bucket walk is unchanged; only the charging line depends on the type
        for (int i = 0; i < items.length; i++) {
            String[] curr = items[i].split(",", -1);
            String product = curr[0];
            int remaining = Integer.parseInt(curr[1]);

            for (String[] currule : tiers.get(product).values()) {
                if (remaining == 0) {
                    break;                                   // every unit is priced
                }
                String type = currule[2];
                int minQuantity = Integer.parseInt(currule[3]);
                String maxQuantity = currule[4];
                int amount = Integer.parseInt(currule[5]);

                // how many units go into this tier
                int finalq;
                if (maxQuantity.equals("*")) {
                    finalq = remaining;                      // no upper limit: everything left
                } else {
                    int maxxxQ = Integer.parseInt(maxQuantity);
                    finalq = Math.min(remaining, maxxxQ - minQuantity);   // only what fits AND what's left
                }

                // the only new part: how this tier charges
                if (type.equals("fixed")) {
                    if (finalq > 0) {
                        total += amount;                     // one flat fee, only if a unit actually entered
                    }
                } else {
                    total += amount * finalq;                // incremental: per unit, like Part 2
                }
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
        String[] rules = {"US,mouse,incremental,0,*,550", "US,laptop,fixed,0,2,1000", "US,laptop,incremental,3,*,900",
                "CA,mouse,incremental,0,*,750", "CA,laptop,fixed,0,2,1100", "CA,laptop,incremental,3,*,1000"};
        String[] items = {"mouse,20", "laptop,5"};
        check("official example 1 (US)", calculateMixedShippingCost("US", items, rules), 14700);
        check("official example 2 (CA)", calculateMixedShippingCost("CA", items, rules), 19100);

        // Extra edge cases: [0,10) fixed 500, [10,*) incremental 40
        String[] t = {"US,box,fixed,0,10,500", "US,box,incremental,10,*,40"};
        check("1 unit pays the full flat fee", calculateMixedShippingCost("US", new String[]{"box,1"}, t), 500);
        check("10 units: still one flat fee", calculateMixedShippingCost("US", new String[]{"box,10"}, t), 500);
        check("12 units: flat fee + 2 x 40", calculateMixedShippingCost("US", new String[]{"box,12"}, t), 580);
        check("0 units: the fixed tier is NOT charged", calculateMixedShippingCost("US", new String[]{"box,0"}, t), 0);
        String[] twoFixed = {"US,box,fixed,0,5,300", "US,box,fixed,5,*,200"};
        check("crossing into a second fixed tier adds its flat fee once", calculateMixedShippingCost("US", new String[]{"box,6"}, twoFixed), 500);
        check("staying in the first fixed tier never pays the second", calculateMixedShippingCost("US", new String[]{"box,5"}, twoFixed), 300);

        System.out.println(passed + " passed, " + failed + " failed");
    }
}
