import java.util.*;

// Day 3, Concepts 4-5: HashMap basics, looping, getOrDefault, merge, computeIfAbsent.
// Run: java MapBasicsAndMerge.java
//
// Expected output:
//   acct_1=7500 missing=null withDefault=0
//   acct_1 -> 7500
//   acct_2 -> 1200
//   total 8700
//   counts {eur=3, gbp=1, usd=1}
//   spend {books=1299, cafe=830} largest {books=1299, cafe=450}
//   byCity {cork=[ben], dublin=[asha, chen]}
//   non-zero {b=300}
public class MapBasicsAndMerge {

    public static void main(String[] args) {
        Map<String, Long> balances = new HashMap<>();
        balances.put("acct_1", 5000L);
        balances.put("acct_2", 1200L);
        balances.put("acct_1", 7500L);                       // overwrites
        System.out.println("acct_1=" + balances.get("acct_1")
                + " missing=" + balances.get("acct_9")
                + " withDefault=" + balances.getOrDefault("acct_9", 0L));

        long total = 0;
        for (Map.Entry<String, Long> e : new TreeMap<>(balances).entrySet()) {   // TreeMap copy = stable print order
            System.out.println(e.getKey() + " -> " + e.getValue());
            total += e.getValue();
        }
        System.out.println("total " + total);

        // Counting with merge
        Map<String, Integer> counts = new TreeMap<>();
        for (String c : List.of("eur", "usd", "eur", "gbp", "eur")) {
            counts.merge(c, 1, Integer::sum);
        }
        System.out.println("counts " + counts);

        // Summing and keeping the maximum with merge
        Map<String, Long> spend = new TreeMap<>();
        Map<String, Long> largest = new TreeMap<>();
        long[] amounts = {450, 1299, 380};
        String[] merchants = {"cafe", "books", "cafe"};
        for (int i = 0; i < merchants.length; i++) {
            spend.merge(merchants[i], amounts[i], Long::sum);
            largest.merge(merchants[i], amounts[i], Long::max);
        }
        System.out.println("spend " + spend + " largest " + largest);

        // Grouping with computeIfAbsent
        Map<String, List<String>> byCity = new TreeMap<>();
        String[][] people = {{"dublin", "asha"}, {"cork", "ben"}, {"dublin", "chen"}};
        for (String[] p : people) {
            byCity.computeIfAbsent(p[0], k -> new ArrayList<>()).add(p[1]);
        }
        System.out.println("byCity " + byCity);

        // Removing entries safely
        Map<String, Long> withZeros = new HashMap<>(Map.of("a", 0L, "b", 300L, "c", 0L));
        withZeros.entrySet().removeIf(e -> e.getValue() == 0L);
        System.out.println("non-zero " + withZeros);
    }
}
