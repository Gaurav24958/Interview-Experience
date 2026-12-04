import java.util.*;

// Day 2 exercises, Levels 1 and 2 (the full descriptions are in this day's notebooks).
// Fill in every TODO, then run:  java StringDrills.java
// Don't change main() or check(): the tests are your spec.
public class StringDrills {

    // L1.2  First letter of each word, uppercased. Words are separated by one or more spaces,
    //       and there may be spaces at either end.
    static String initials(String fullName) {
        // TODO
        return "";
    }

    // L1.3  true only if s has at least one character and every character is a digit 0-9.
    static boolean isAllDigits(String s) {
        // TODO
        return false;
    }

    // L1.4  The text after the LAST '.', or "" if there's no '.'.
    static String fileExtension(String fileName) {
        // TODO
        return "";
    }

    // L2.1  Strip both ends and collapse every run of whitespace inside into one space.
    static String normalizeSpaces(String s) {
        // TODO
        return "";
    }

    // L2.2  Replace every character except the last 4 with '*'.
    //       If the input has 4 or fewer characters, return it unchanged.
    static String maskCard(String number) {
        // TODO
        return "";
    }

    // L2.3  The input is comma-separated. Add up every piece that is a valid whole number
    //       (after stripping spaces). Ignore pieces that aren't.
    static long sumValidNumbers(String csv) {
        // TODO
        return 0;
    }

    // L2.4  Item name left-aligned in 10 characters, a '|', then quantity right-aligned in 3.
    static String receiptLine(String item, int qty) {
        // TODO
        return "";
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
        check("L1.2 two words", initials("Ada Lovelace"), "AL");
        check("L1.2 lowercase input", initials("grace brewster hopper"), "GBH");
        check("L1.2 messy spaces", initials("  alan   turing "), "AT");

        check("L1.3 digits", isAllDigits("12345"), true);
        check("L1.3 letter inside", isAllDigits("12a45"), false);
        check("L1.3 empty", isAllDigits(""), false);
        check("L1.3 leading space", isAllDigits(" 12"), false);

        check("L1.4 several dots", fileExtension("report.final.pdf"), "pdf");
        check("L1.4 no dot", fileExtension("README"), "");
        check("L1.4 dot at end", fileExtension("archive."), "");
        check("L1.4 dot at start", fileExtension(".gitignore"), "gitignore");

        check("L2.1 messy", normalizeSpaces("  The   quick \t fox  "), "The quick fox");
        check("L2.1 already clean", normalizeSpaces("hi there"), "hi there");
        check("L2.1 only spaces", normalizeSpaces("    "), "");

        check("L2.2 16 digits", maskCard("4242424242424242"), "************4242");
        check("L2.2 5 chars", maskCard("12345"), "*2345");
        check("L2.2 4 chars", maskCard("1234"), "1234");
        check("L2.2 empty", maskCard(""), "");

        check("L2.3 mixed", sumValidNumbers("3, 7, x, 10"), 20L);
        check("L2.3 empty", sumValidNumbers(""), 0L);
        check("L2.3 blanks", sumValidNumbers(" , ,5"), 5L);
        check("L2.3 negative and big", sumValidNumbers("-4,3000000000"), 2999999996L);
        check("L2.3 decimals ignored", sumValidNumbers("1.5,2"), 2L);

        check("L2.4 short item", receiptLine("pen", 3), "pen       |  3");
        check("L2.4 exact width", receiptLine("calculator", 12), "calculator| 12");

        System.out.println(passed + " passed, " + failed + " failed");
    }
}
