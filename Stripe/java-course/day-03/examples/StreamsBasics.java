import java.util.*;
import java.util.stream.*;

// Day 3, Concept 11: stream pipelines and Collectors.groupingBy.
// Run: java StreamsBasics.java
//
// Expected output:
//   [books, cafe, taxi] total=6050 cafe=2
//   count {books=2, cafe=2, taxi=1} sum {books=2700, cafe=2250, taxi=1100}
//   loop  {books=2700, cafe=2250, taxi=1100} same? true
public class StreamsBasics {

    record Txn(String id, String merchant, long amountCents) {}

    public static void main(String[] args) {
        List<Txn> txns = List.of(new Txn("t1", "cafe", 450), new Txn("t2", "books", 2400), new Txn("t3", "cafe", 1800),
                new Txn("t4", "taxi", 1100), new Txn("t5", "books", 300));

        List<String> bigMerchants = txns.stream()
                .filter(t -> t.amountCents() > 1000)
                .map(Txn::merchant)
                .distinct()
                .toList();
        long total = txns.stream().mapToLong(Txn::amountCents).sum();
        long cafeCount = txns.stream().filter(t -> t.merchant().equals("cafe")).count();
        System.out.println(bigMerchants + " total=" + total + " cafe=" + cafeCount);

        Map<String, Long> countBy = txns.stream()
                .collect(Collectors.groupingBy(Txn::merchant, TreeMap::new, Collectors.counting()));
        Map<String, Long> sumBy = txns.stream()
                .collect(Collectors.groupingBy(Txn::merchant, TreeMap::new, Collectors.summingLong(Txn::amountCents)));
        System.out.println("count " + countBy + " sum " + sumBy);

        // The same sum with a loop: equally good in an interview
        Map<String, Long> sumLoop = new TreeMap<>();
        for (Txn t : txns) sumLoop.merge(t.merchant(), t.amountCents(), Long::sum);
        System.out.println("loop  " + sumLoop + " same? " + sumLoop.equals(sumBy));
    }
}
