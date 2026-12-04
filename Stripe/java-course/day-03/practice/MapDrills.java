import java.util.*;
import java.util.stream.*;

// Day 3 practice, Levels 1-2: the notebook exercises as one interview-style Java file.
// Fill in every TODO, then run:  java MapDrills.java   (from this folder)
// Don't change the records, main() or check(): the tests are your spec.
// Full descriptions: this day's notebooks
public class MapDrills {

    record Txn(String id, String merchant, long amountCents) {
        public Txn {
            if (id == null || id.isBlank()) throw new IllegalArgumentException("missing id");
            merchant = merchant.strip().toLowerCase();
        }
    }

    record Ticket(String id, int priority, int seq) {}

    static Map<String, Long> spendByCustomer(List<String> lines) {
        Map<String, Long> totals = new HashMap<>();
        // TODO
        return totals;
    }

    static Map<String, List<String>> itemsByTable(List<String> lines) {
        Map<String, List<String>> result = new HashMap<>();
        // TODO
        return result;
    }

    static Map<String, Long> biggestPaymentPerMerchant(List<String> lines) {
        Map<String, Long> result = new HashMap<>();
        // TODO
        return result;
    }

    static Map<String, Long> withoutZeroBalances(Map<String, Long> balances) {
        Map<String, Long> result = new HashMap<>();
        // TODO
        return result;
    }

    static List<String> firstSeenUnique(List<String> ids) {
        // TODO
        return new ArrayList<>();
    }

    static List<String> repeatedEventIds(List<String> deliveries) {
        List<String> repeated = new ArrayList<>();
        // TODO
        return repeated;
    }

    static String chapterFor(TreeMap<Integer, String> starts, int page) {
        // TODO
        return "";
    }

    static List<String> sharedMerchants(List<String> fileA, List<String> fileB) {
        // TODO
        return new ArrayList<>();
    }

    static List<Txn> largestFirst(List<Txn> input) {
        List<Txn> result = new ArrayList<>(input);
        // TODO
        return result;
    }

    static Txn smallestPayment(List<Txn> input) {
        // TODO
        return null;
    }

    static List<String> merchantLeaderboard(List<Txn> input) {
        List<String> lines = new ArrayList<>();
        // TODO
        return lines;
    }

    static List<String> finalText(List<String> commands) {
        Deque<String> stack = new ArrayDeque<>();
        // TODO
        return new ArrayList<>();
    }

    static List<String> serveOrder(List<Ticket> tickets) {
        List<String> served = new ArrayList<>();
        // TODO
        return served;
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
        check("1.1 sums", spendByCustomer(List.of("c1,250", "c2,100", "c1,50")), Map.of("c1", 300L, "c2", 100L));
        check("1.1 spaces + blank line", spendByCustomer(List.of(" c3 , 999 ", "", "c3,1")), Map.of("c3", 1000L));
        check("1.1 beyond int range", spendByCustomer(List.of("big,2000000000", "big,2000000000")), Map.of("big", 4000000000L));
        check("1.1 empty", spendByCustomer(List.of()), Map.of());

        check("1.2 groups in order", itemsByTable(List.of("T1,latte", "T2,tea", "T1,scone", "T1,latte")),
            Map.of("T1", List.of("latte", "scone", "latte"), "T2", List.of("tea")));
        check("1.2 one table", itemsByTable(List.of("T9,water")), Map.of("T9", List.of("water")));
        check("1.2 empty", itemsByTable(List.of()), Map.of());

        check("1.3 max", biggestPaymentPerMerchant(List.of("m1,100", "m1,900", "m2,5", "m1,300")), Map.of("m1", 900L, "m2", 5L));
        check("1.3 negative refunds", biggestPaymentPerMerchant(List.of("m3,-50", "m3,-10")), Map.of("m3", -10L));

        Map<String, Long> bal14 = Map.of("a", 0L, "b", -20L, "c", 5L);
        check("1.4 filters zeros", withoutZeroBalances(bal14), Map.of("b", -20L, "c", 5L));
        check("1.4 input unchanged", bal14.size(), 3);
        check("1.4 all zero", withoutZeroBalances(Map.of("x", 0L)), Map.of());

        check("2.1 basic", firstSeenUnique(List.of("b", "a", "b", "c", "a")), List.of("b", "a", "c"));
        check("2.1 no dups", firstSeenUnique(List.of("x", "y")), List.of("x", "y"));
        check("2.1 empty", firstSeenUnique(List.of()), List.of());

        check("2.2 basic", repeatedEventIds(List.of("e1", "e2", "e1", "e3", "e2", "e1")), List.of("e1", "e2"));
        check("2.2 order of 2nd delivery", repeatedEventIds(List.of("e5", "e6", "e6", "e5")), List.of("e6", "e5"));
        check("2.2 none", repeatedEventIds(List.of("a", "b")), List.of());

        TreeMap<Integer, String> book = new TreeMap<>(Map.of(5, "One", 30, "Two", 61, "Three"));
        check("2.3 middle", chapterFor(book, 44), "Two");
        check("2.3 exact start", chapterFor(book, 61), "Three");
        check("2.3 after last", chapterFor(book, 500), "Three");
        check("2.3 before first", chapterFor(book, 2), "front matter");

        check("2.4 basic", sharedMerchants(List.of("zara", "amazon", "uber", "amazon"), List.of("uber", "lidl", "amazon")), List.of("amazon", "uber"));
        check("2.4 none", sharedMerchants(List.of("a"), List.of("b")), List.of());

        Txn a = new Txn("t2", "cafe", 500), b = new Txn("t1", "cafe", 500), c = new Txn("t3", "taxi", 9000), d = new Txn("t0", "cafe", -100);
        List<Txn> in31 = List.of(a, b, c, d);
        check("3.1 order", largestFirst(in31), List.of(c, b, a, d));
        check("3.1 input unchanged", in31, List.of(a, b, c, d));
        check("3.1 empty", largestFirst(List.of()), List.of());

        check("3.2 min", smallestPayment(List.of(a, b, c)), b);
        check("3.2 negative", smallestPayment(in31), d);

        List<Txn> in33 = List.of(new Txn("1", "taxi", 700), new Txn("2", "cafe", 300), new Txn("3", "books", 1000),
            new Txn("4", "cafe", 400), new Txn("5", "taxi", 300));
        check("3.3 leaderboard", merchantLeaderboard(in33), List.of("books:1000", "taxi:1000", "cafe:700"));
        check("3.3 empty", merchantLeaderboard(List.of()), List.of());

        check("4.1 basic", finalText(List.of("type hello", "type wrold", "undo", "type world")), List.of("hello", "world"));
        check("4.1 too many undos", finalText(List.of("type a", "undo", "undo")), List.of());
        check("4.1 no commands", finalText(List.of()), List.of());

        check("4.2 order", serveOrder(List.of(new Ticket("x", 2, 1), new Ticket("y", 1, 5), new Ticket("z", 2, 0), new Ticket("w", 1, 2))), List.of("w", "y", "z", "x"));
        check("4.2 empty", serveOrder(List.of()), List.of());

        System.out.println(passed + " passed, " + failed + " failed");
    }
}
