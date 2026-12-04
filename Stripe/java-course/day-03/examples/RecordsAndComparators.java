import java.util.*;

// Day 3, Concepts 8-9: records (with a compact constructor) and Comparator chains.
// Run: java RecordsAndComparators.java
//
// Expected output:
//   Txn[id=t1, merchant=cafe, amountCents=450] equals normalised copy? true
//   amount asc, id asc:        [t1, t2, t3, t4]
//   amount DESC, id asc:       [t3, t4, t1, t2]
//   whole chain reversed (!):  [t4, t3, t2, t1]
//   lambda version:            [t3, t4, t1, t2]
//   smallest t1
//   rejected: missing id
public class RecordsAndComparators {

    record Txn(String id, String merchant, long amountCents) {
        Txn {                                         // compact constructor (no "public" needed inside a class)
            if (id == null || id.isBlank()) throw new IllegalArgumentException("missing id");
            merchant = merchant.strip().toLowerCase();
        }
    }

    static List<String> ids(List<Txn> txns) {
        List<String> out = new ArrayList<>();
        for (Txn t : txns) out.add(t.id());
        return out;
    }

    public static void main(String[] args) {
        Txn t = new Txn("t1", "  Cafe ", 450);
        System.out.println(t + " equals normalised copy? " + t.equals(new Txn("t1", "CAFE", 450)));

        List<Txn> txns = new ArrayList<>(List.of(
                new Txn("t3", "books", 1200), new Txn("t1", "cafe", 450),
                new Txn("t2", "books", 450), new Txn("t4", "cafe", 1200)));

        txns.sort(Comparator.comparingLong(Txn::amountCents).thenComparing(Txn::id));
        System.out.println("amount asc, id asc:        " + ids(txns));

        txns.sort(Comparator.comparingLong(Txn::amountCents).reversed().thenComparing(Txn::id));
        System.out.println("amount DESC, id asc:       " + ids(txns));

        txns.sort(Comparator.comparingLong(Txn::amountCents).thenComparing(Txn::id).reversed());
        System.out.println("whole chain reversed (!):  " + ids(txns));

        txns.sort((a, b) -> {                         // the same "amount desc, id asc" with a plain lambda
            int byAmount = Long.compare(b.amountCents(), a.amountCents());
            return byAmount != 0 ? byAmount : a.id().compareTo(b.id());
        });
        System.out.println("lambda version:            " + ids(txns));

        Txn smallest = Collections.min(txns, Comparator.comparingLong(Txn::amountCents).thenComparing(Txn::id));
        System.out.println("smallest " + smallest.id());

        try {
            new Txn(" ", "cafe", 1);
        } catch (IllegalArgumentException e) {
            System.out.println("rejected: " + e.getMessage());
        }
    }
}
