import java.util.*;

/*
 * Running example used in every comment below (official example 1):
 *
 *   country = "US"
 *   items   = "mouse,20", "laptop,5"
 *   rules   = "US,mouse,0,*,550", "US,laptop,0,2,1000", "US,laptop,3,*,900",
 *             "CA,mouse,0,*,750", "CA,laptop,0,2,1100", "CA,laptop,3,*,1000"
 *   output  = 15700   (mice 20 x 550 = 11000; laptops 2 x 1000 + 3 x 900 = 4700)
 */
public class ShippingCostTiered {

    public static int calculateTieredShippingCost(String country, String[] items, String[] rules) {
        int total = 0;

        // ---------- Step 1: Parsing Rules: product -> (minQuantity -> rule), only for this country ----------
        // Input:  the six rules above, country "US"
        // Output: tiers {mouse  -> {0 -> [US,mouse,0,*,550]},
        //                laptop -> {0 -> [US,laptop,0,2,1000], 3 -> [US,laptop,3,*,900]}}
        // Why:    the TreeMap keeps each product's tiers sorted by minQuantity, even if the rules are shuffled;
        //         CA rules are skipped because this order goes to the US
        Map<String, TreeMap<Integer, String[]>> tiers = new HashMap<>();

        for (int i = 0; i < rules.length; i++) {
            String[] currule = rules[i].split(",", -1);
            String destinationCountry = currule[0];
            String product = currule[1];
            int minQuantity = Integer.parseInt(currule[2]);

            if (country.equals(destinationCountry)) {
                if (!tiers.containsKey(product)) {
                    tiers.put(product, new TreeMap<>());
                }
                tiers.get(product).put(minQuantity, currule);
            }
        }

        // ---------- Step 2: Pricing items: walk each item's tiers from lowest to highest ----------
        // Input:  "laptop,5" with tiers [0,2) @ 1000 and [3,*) @ 900
        // Output: [0,2): min(5, 2) = 2 units -> 2000, remaining 3
        //         [3,*): no limit, all 3 units -> 2700, remaining 0          laptop total 4700
        // Why:    each tier only takes what fits AND what's left: Math.min(remaining, capacity)
        for (int i = 0; i < items.length; i++) {
            String[] curr = items[i].split(",", -1);
            String product = curr[0];
            int remaining = Integer.parseInt(curr[1]);

            for (String[] currule : tiers.get(product).values()) {
                if (remaining == 0) {
                    break;                                   // every unit is priced
                }
                int minQuantity = Integer.parseInt(currule[2]);
                String maxQuantity = currule[3];
                int amount = Integer.parseInt(currule[4]);

                if (maxQuantity.equals("*")) {
                    total += amount * remaining;             // no upper limit: everything left goes here
                    remaining = 0;
                } else {
                    int maxxxQ = Integer.parseInt(maxQuantity);
                    int finalq = Math.min(remaining, maxxxQ - minQuantity);   // only what fits AND what's left
                    remaining -= finalq;
                    total += amount * finalq;
                }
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
        String[] rules = {"US,mouse,0,*,550", "US,laptop,0,2,1000", "US,laptop,3,*,900",
                "CA,mouse,0,*,750", "CA,laptop,0,2,1100", "CA,laptop,3,*,1000"};
        String[] items = {"mouse,20", "laptop,5"};
        check("official example 1 (US)", calculateTieredShippingCost("US", items, rules), 15700);
        check("official example 2 (CA)", calculateTieredShippingCost("CA", items, rules), 20200);

        // Extra edge cases: tiers [0,10) @100, [10,20) @80, [20,*) @50
        String[] t = {"US,box,0,10,100", "US,box,10,20,80", "US,box,20,*,50"};
        check("9 units: all in tier 1", calculateTieredShippingCost("US", new String[]{"box,9"}, t), 900);
        check("10 units: exactly fills tier 1", calculateTieredShippingCost("US", new String[]{"box,10"}, t), 1000);
        check("11 units: 1 spills into tier 2", calculateTieredShippingCost("US", new String[]{"box,11"}, t), 1080);
        check("20 units: fills tiers 1 and 2", calculateTieredShippingCost("US", new String[]{"box,20"}, t), 1800);
        check("25 units: 5 in the unbounded tier", calculateTieredShippingCost("US", new String[]{"box,25"}, t), 2050);
        String[] shuffled = {"US,box,20,*,50", "US,box,0,10,100", "US,box,10,20,80"};
        check("rules in shuffled order give the same answer", calculateTieredShippingCost("US", new String[]{"box,25"}, shuffled), 2050);
        check("quantity 0 -> 0", calculateTieredShippingCost("US", new String[]{"box,0"}, t), 0);
        check("laptop with 2 units only uses the first tier", calculateTieredShippingCost("US", new String[]{"laptop,2"}, rules), 2000);

        check("same product twice = two items (5 then 7)", calculateTieredShippingCost("US", new String[]{"box,5", "box,7"}, t), 1200);
        check("rules for products not in the order are ignored", calculateTieredShippingCost("US", new String[]{"mouse,2"}, rules), 1100);
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
