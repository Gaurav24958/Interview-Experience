// Day 2, Concept 8: String.format for neat, aligned output.
// Run:  java FormattingOutput.java
//
// Expected output (the | characters show where each column starts and ends):
//   |Item      |   Qty|
//   |pen       |    12|
//   |notebook  |     3|
//   |stapler   |   150|
//   Total: 165 items
//   Price: 4.50
//   Order #007
public class FormattingOutput {
    public static void main(String[] args) {
        String[] items = {"pen", "notebook", "stapler"};
        int[] qty = {12, 3, 150};

        // %-10s : a String, padded to 10 characters, LEFT-aligned (the minus sign)
        // %6d   : a whole number, padded to 6 characters, right-aligned
        // %n    : a newline
        System.out.printf("|%-10s|%6s|%n", "Item", "Qty");
        int total = 0;
        for (int i = 0; i < items.length; i++) {
            System.out.print(String.format("|%-10s|%6d|%n", items[i], qty[i]));
            total += qty[i];
        }

        System.out.println(String.format("Total: %d items", total));
        System.out.println(String.format("Price: %.2f", 4.5));    // %.2f : 2 digits after the point
        System.out.println(String.format("Order #%03d", 7));      // %03d : pad with zeros to width 3
    }
}
