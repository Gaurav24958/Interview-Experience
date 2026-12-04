import java.util.*;

// Day 2, Part 0 warm-up (supplementary): Java basics.
// Fill in every TODO, then run:  java BasicsWarmup.java
// Don't change main() or check(): the tests are your spec.
public class BasicsWarmup {

    record Txn(String id, String merchant, long amountCents) {}

    // E1. Return the largest number in the array. The array always has at least one element.
    // Hint: start with nums[0], then loop.
    static int maxOf(int[] nums) {
        // TODO
        return 0;
    }

    // E2. Return the total of all amounts.
    // Careful: the total can be bigger than an int can hold.
    static long sumCents(List<Long> amounts) {
        // TODO
        return 0;
    }

    // E3. Count how many amounts are STRICTLY greater than threshold.
    static int countAbove(List<Long> amounts, long threshold) {
        // TODO
        return 0;
    }

    // E4. Map a status to a label using a switch expression:
    //   "succeeded"             -> "OK"
    //   "failed" or "canceled"  -> "NOT OK"
    //   anything else           -> "UNKNOWN"
    static String label(String status) {
        // TODO
        return "";
    }

    // E5. Return the total amount of all transactions whose merchant equals `merchant`.
    // Compare Strings with .equals, never ==.
    static long totalForMerchant(List<Txn> txns, String merchant) {
        // TODO
        return 0;
    }

    // E6. Return a NEW list with only the ids of transactions of at least minCents (inclusive),
    // in the same order as the input.
    static List<String> idsAtLeast(List<Txn> txns, long minCents) {
        // TODO
        return List.of();
    }

    // ---------------- tests: don't edit below this line ----------------

    static int passed = 0, failed = 0;

    static void check(String name, Object got, Object want) {
        if (Objects.equals(got, want)) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name + "\n   got:  " + got + "\n   want: " + want);
        }
    }

    public static void main(String[] args) {
        check("E1 max of mixed", maxOf(new int[]{3, 9, 2}), 9);
        check("E1 single element", maxOf(new int[]{-5}), -5);
        check("E1 all negative", maxOf(new int[]{-8, -3, -10}), -3);

        check("E2 small sum", sumCents(List.of(100L, 250L, 50L)), 400L);
        check("E2 empty list", sumCents(List.of()), 0L);
        check("E2 no overflow", sumCents(List.of(2_000_000_000L, 2_000_000_000L)), 4_000_000_000L);

        check("E3 some above", countAbove(List.of(100L, 500L, 1000L), 400L), 2);
        check("E3 equal is not above", countAbove(List.of(400L), 400L), 0);

        check("E4 succeeded", label("succeeded"), "OK");
        check("E4 failed", label("failed"), "NOT OK");
        check("E4 canceled", label("canceled"), "NOT OK");
        check("E4 unknown", label("pending"), "UNKNOWN");

        List<Txn> txns = List.of(
                new Txn("t1", "acme", 1000),
                new Txn("t2", "globex", 250),
                new Txn("t3", "acme", 500));
        check("E5 acme total", totalForMerchant(txns, "acme"), 1500L);
        check("E5 missing merchant", totalForMerchant(txns, "initech"), 0L);
        // new String(...) makes a different object with the same text: catches == bugs
        check("E5 equals not ==", totalForMerchant(txns, new String("globex")), 250L);

        check("E6 at least 500", idsAtLeast(txns, 500), List.of("t1", "t3"));
        check("E6 none", idsAtLeast(txns, 5000), List.of());

        System.out.println(passed + " passed, " + failed + " failed");
    }
}
