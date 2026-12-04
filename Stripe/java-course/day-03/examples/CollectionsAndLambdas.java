import java.util.*;

// Day 3, Concepts 1-3: collections, generics, boxing, lambdas and method references.
// Run: java CollectionsAndLambdas.java
//
// Expected output:
//   [zoe, asha, ben] size=3
//   127 == 127: true, 1000 == 1000: false, 1000 equals 1000: true
//   after removes: [10]
//   asha
//   ben
//   chen
//   List.of can't be changed -> copy it: [a, b]
public class CollectionsAndLambdas {

    public static void main(String[] args) {
        List<String> names = new ArrayList<>();      // interface on the left, implementation on the right
        names.add("asha");
        names.add("ben");
        names.add(0, "zoe");
        System.out.println(names + " size=" + names.size());

        // Boxing traps
        Integer smallA = 127, smallB = 127, bigA = 1000, bigB = 1000;
        System.out.println("127 == 127: " + (smallA == smallB) + ", 1000 == 1000: " + (bigA == bigB)
                + ", 1000 equals 1000: " + bigA.equals(bigB));

        List<Integer> amounts = new ArrayList<>(List.of(10, 20, 30));
        amounts.remove(1);                            // removes INDEX 1 (the value 20)
        amounts.remove(Integer.valueOf(30));          // removes the VALUE 30
        System.out.println("after removes: " + amounts);

        // Lambdas and method references
        List<String> raw = new ArrayList<>(List.of("  asha ", "", "BEN", "   ", "chen"));
        raw.removeIf(s -> s.isBlank());
        raw.replaceAll(s -> s.strip().toLowerCase());
        raw.forEach(System.out::println);

        // List.of is immutable: copy before changing
        List<String> fixed = List.of("a", "b");
        try {
            fixed.add("c");
        } catch (UnsupportedOperationException e) {
            System.out.println("List.of can't be changed -> copy it: " + new ArrayList<>(fixed));
        }
    }
}
