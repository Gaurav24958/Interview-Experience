import java.util.*;

public class ShippingCostFixed {

    public static int calculateShippingCost(String country, String[] items, String[] rules) {
        // ---------- Step 1: load the price list ----------
        // Key "country|product" -> cost per unit, e.g. "US|mouse" -> 550.
        // Every item needs "the price of THIS product in THIS country", so a map gives it in one lookup.
        Map<String, Long> costPerUnit = new HashMap<>();
        for (String rule : rules) {
            String[] parts = rule.split(",");
            String ruleCountry = parts[0].trim();
            String product = parts[1].trim();
            long cost = Long.parseLong(parts[2].trim());
            costPerUnit.put(ruleCountry + "|" + product, cost);
        }

        // ---------- Step 2: price every item and add it up ----------
        long total = 0;   // long, so a big order can't overflow while we add
        for (String item : items) {
            String[] parts = item.split(",");
            String product = parts[0].trim();
            long quantity = Long.parseLong(parts[1].trim());

            Long cost = costPerUnit.get(country + "|" + product);   // null if there is no rule
            if (cost == null) {
                throw new IllegalArgumentException("No shipping rule for " + product + " to " + country);
            }
            total = total + quantity * cost;
        }

        // The required signature returns int, so convert at the very end.
        return (int) total;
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
        String[] rules = {"US,mouse,550", "US,laptop,1000", "CA,mouse,750", "CA,laptop,1100"};
        check("official example 1 (US)", calculateShippingCost("US", new String[]{"mouse,20", "laptop,5"}, rules), 16000);
        check("official example 2 (CA)", calculateShippingCost("CA", new String[]{"mouse,20", "laptop,5"}, rules), 20500);

        // Extra edge cases
        check("no items -> 0", calculateShippingCost("US", new String[]{}, rules), 0);
        check("quantity 0 costs nothing", calculateShippingCost("US", new String[]{"mouse,0"}, rules), 0);
        check("same product listed twice is added twice", calculateShippingCost("US", new String[]{"mouse,1", "mouse,2"}, rules), 1650);
        check("spaces after commas are fine", calculateShippingCost("CA", new String[]{"mouse, 2"}, new String[]{"CA, mouse, 750"}), 1500);
        boolean threw = false;
        try {
            calculateShippingCost("FR", new String[]{"mouse,1"}, rules);
        } catch (IllegalArgumentException e) {
            threw = true;
        }
        check("missing rule throws (instead of silently charging 0)", threw ? 1 : 0, 1);

        System.out.println(passed + " passed, " + failed + " failed");
    }
}
