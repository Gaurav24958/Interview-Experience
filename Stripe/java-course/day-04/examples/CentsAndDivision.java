// Day 4, Concepts 1-3: money as long cents, overflow, integer division and remainder.
// Run: java CentsAndDivision.java
//
// Expected output:
//   0.1 + 0.2 = 0.30000000000000004   0.29 * 100 = 28.999999999999996
//   Integer.MAX_VALUE + 1 = -2147483648
//   int*int into long: 1410065408   (long) first: 10000000000
//   7/2=3 7%2=1 7/2.0=3.5
//   -7/2=-3 floorDiv=-4 floorMod=1
//   1205 cents -> €12.05
//   7 cents -> €0.07
//   0 cents -> €0.00
//   -350 cents -> -€3.50
//   split 1000 / 3: 334 333 333
public class CentsAndDivision {

    static String formatEuros(long cents) {
        String sign = cents < 0 ? "-" : "";
        long abs = Math.abs(cents);
        return String.format("%s€%d.%02d", sign, abs / 100, abs % 100);
    }

    public static void main(String[] args) {
        System.out.println("0.1 + 0.2 = " + (0.1 + 0.2) + "   0.29 * 100 = " + (0.29 * 100));

        System.out.println("Integer.MAX_VALUE + 1 = " + (Integer.MAX_VALUE + 1));
        int unitPrice = 100_000, quantity = 100_000;
        long wrong = unitPrice * quantity;          // multiplied as int, overflowed, then widened
        long right = (long) unitPrice * quantity;   // widened first
        System.out.println("int*int into long: " + wrong + "   (long) first: " + right);

        System.out.println("7/2=" + (7 / 2) + " 7%2=" + (7 % 2) + " 7/2.0=" + (7 / 2.0));
        System.out.println("-7/2=" + (-7 / 2) + " floorDiv=" + Math.floorDiv(-7, 2) + " floorMod=" + Math.floorMod(-7, 2));

        for (long c : new long[]{1205, 7, 0, -350}) {
            System.out.println(c + " cents -> " + formatEuros(c));
        }

        // Splitting 1000 cents three ways without losing a cent
        long total = 1000;
        int people = 3;
        long base = total / people, leftover = total % people;
        StringBuilder shares = new StringBuilder();
        for (int i = 0; i < people; i++) {
            shares.append(i < leftover ? base + 1 : base).append(' ');
        }
        System.out.println("split " + total + " / " + people + ": " + shares.toString().trim());
    }
}
