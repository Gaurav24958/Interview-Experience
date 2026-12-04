import java.util.*;

// Day 3, Concepts 6-7: LinkedHashMap / TreeMap order, TreeMap navigation, sets.
// Run: java OrderedMapsAndSets.java
//
// Expected output:
//   Linked: {zoe=0, asha=1, mike=2, ben=3, kira=4}
//   Tree:   {asha=1, ben=3, kira=4, mike=2, zoe=0}
//   page 57 is in Refunds; floorKey(23)=23; lowerKey(23)=1; ceilingKey(81)=null
//   pay_1 new
//   pay_2 new
//   pay_1 DUPLICATE
//   first-seen unique [pay_7, pay_3, pay_9], sorted [pay_3, pay_7, pay_9]
//   in both [amazon, netflix]
public class OrderedMapsAndSets {

    public static void main(String[] args) {
        String[] arrivals = {"zoe", "asha", "mike", "ben", "kira"};
        Map<String, Integer> linked = new LinkedHashMap<>();
        Map<String, Integer> tree = new TreeMap<>();
        for (int i = 0; i < arrivals.length; i++) {
            linked.put(arrivals[i], i);
            tree.put(arrivals[i], i);
        }
        System.out.println("Linked: " + linked);
        System.out.println("Tree:   " + tree);

        TreeMap<Integer, String> chapterStarts = new TreeMap<>(Map.of(1, "Intro", 23, "Payments", 51, "Refunds", 80, "Disputes"));
        System.out.println("page 57 is in " + chapterStarts.floorEntry(57).getValue()
                + "; floorKey(23)=" + chapterStarts.floorKey(23)
                + "; lowerKey(23)=" + chapterStarts.lowerKey(23)
                + "; ceilingKey(81)=" + chapterStarts.ceilingKey(81));

        Set<String> seen = new HashSet<>();
        for (String id : List.of("pay_1", "pay_2", "pay_1")) {
            boolean isNew = seen.add(id);
            System.out.println(id + (isNew ? " new" : " DUPLICATE"));
        }

        List<String> ids = List.of("pay_7", "pay_3", "pay_7", "pay_9", "pay_3");
        System.out.println("first-seen unique " + new LinkedHashSet<>(ids) + ", sorted " + new TreeSet<>(ids));

        Set<String> both = new TreeSet<>(Set.of("netflix", "spotify", "amazon"));
        both.retainAll(Set.of("amazon", "uber", "netflix"));
        System.out.println("in both " + both);
    }
}
