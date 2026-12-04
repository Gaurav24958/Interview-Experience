// Day 2, Concept 7: turning text into numbers, and handling text that isn't a number.
// Run:  java SafeNumberParsing.java
//
// Expected output:
//   "42" -> 42
//   "-7" -> -7
//   " 42" -> ERROR: For input string: " 42"
//   "42.0" -> ERROR: For input string: "42.0"
//   "" -> ERROR: For input string: ""
//   "abc" -> ERROR: For input string: "abc"
//   "3000000000" -> ERROR: For input string: "3000000000"
//   parseLong("3000000000") = 3000000000
//   parseLongOrNull(" 250 ") = 250
//   parseLongOrNull("2,50") = null
public class SafeNumberParsing {

    // Returns the number, or null if the text isn't a valid whole number.
    // Trimming first means " 250 " is accepted.
    static Long parseLongOrNull(String text) {
        try {
            return Long.parseLong(text.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static void main(String[] args) {
        String[] inputs = {"42", "-7", " 42", "42.0", "", "abc", "3000000000"};
        for (String in : inputs) {
            try {
                int value = Integer.parseInt(in);           // may throw
                System.out.println("\"" + in + "\" -> " + value); // skipped if it threw
            } catch (NumberFormatException e) {
                System.out.println("\"" + in + "\" -> ERROR: " + e.getMessage());
            }
        }

        // 3,000,000,000 is too big for int (max 2,147,483,647) but fits in long.
        System.out.println("parseLong(\"3000000000\") = " + Long.parseLong("3000000000"));

        System.out.println("parseLongOrNull(\" 250 \") = " + parseLongOrNull(" 250 "));
        System.out.println("parseLongOrNull(\"2,50\") = " + parseLongOrNull("2,50"));
    }
}
