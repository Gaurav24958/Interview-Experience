import java.util.*;

// Day 4, Concepts 6-8: max/min/clamp, Long.compare, inclusive vs exclusive thresholds, read -> decide -> update.
// Run: java BoundariesAndState.java
//
// Expected output:
//   cap 1840 at 1000: 1000   floor -250 at 0: 0   clamp 57 into [0,50]: 50
//   (int)(big - small) = -1294967296   Long.compare = 1
//   x=9  at least 10: false  more than 10: false
//   x=10  at least 10: true  more than 10: false
//   x=11  at least 10: true  more than 10: true
//   ana: before=0 -> enter
//   ben: before=1 -> enter
//   cy: before=2 -> enter
//   dee: before=3 -> wait
public class BoundariesAndState {

    static boolean atLeast10(int x) { return x >= 10; }   // "10 or more"
    static boolean moreThan10(int x) { return x > 10; }   // "more than 10"

    public static void main(String[] args) {
        System.out.println("cap 1840 at 1000: " + Math.min(1840, 1000) + "   floor -250 at 0: " + Math.max(-250, 0)
                + "   clamp 57 into [0,50]: " + Math.min(Math.max(57, 0), 50));
        long big = 3_000_000_000L, small = 0;
        System.out.println("(int)(big - small) = " + (int) (big - small) + "   Long.compare = " + Long.compare(big, small));

        for (int x = 9; x <= 11; x++) {   // boundary tests: t-1, t, t+1
            System.out.println("x=" + x + "  at least 10: " + atLeast10(x) + "  more than 10: " + moreThan10(x));
        }

        int capacity = 3, inside = 0;
        for (String visitor : List.of("ana", "ben", "cy", "dee")) {
            int before = inside;                    // 1. read
            boolean allowed = before < capacity;    // 2. decide with the BEFORE value
            if (allowed) inside++;                  // 3. update
            System.out.println(visitor + ": before=" + before + " -> " + (allowed ? "enter" : "wait"));
        }
    }
}
