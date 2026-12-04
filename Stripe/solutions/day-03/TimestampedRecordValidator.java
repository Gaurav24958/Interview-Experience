import java.util.*;

// Day 3 · Stripe phone screen · "Validate Timestamped Message Records"
// https://www.fastprep.io/problems/stripe-timestamped-record-validation
//
// QUESTION
// Validate records read from a message file. Each line begins with a datetime
// prefix followed by exactly five record fields. Fields are separated by TAB
// characters. The first field is the datetime prefix and is removed before
// validating (its format is never checked). A line is valid when exactly five
// record fields remain and every one is non-empty after trimming; the first
// record field is the name. Return one boolean per input line, in order.
//
// Run:  java TimestampedRecordValidator.java
public class TimestampedRecordValidator {

    // 1 datetime prefix + 5 record fields = 6 pieces per valid line.
    private static final int RECORD_FIELDS = 5;

    public static boolean[] validateMessageRecords(String[] lines) {
        boolean[] results = new boolean[lines.length];
        for (int i = 0; i < lines.length; i++) {
            results[i] = isValidLine(lines[i]);
        }
        return results;
    }

    private static boolean isValidLine(String line) {
        // Split on the tab character. The -1 keeps empty fields at the END of the line,
        // so "prefix\ta\tb\tc\td\t" correctly has an empty fifth field instead of
        // silently losing it.
        String[] pieces = line.split("\t", -1);

        // pieces[0] is the datetime prefix; everything after it is the record.
        int recordFieldCount = pieces.length - 1;
        if (recordFieldCount != RECORD_FIELDS) {
            return false;
        }

        // Every record field (pieces[1] .. pieces[5]) must have real content.
        // trim() removes spaces at both ends, so "   " becomes "" and counts as empty.
        for (int i = 1; i < pieces.length; i++) {
            if (pieces[i].trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    // ------------------------------- tests -------------------------------

    static int passed = 0, failed = 0;

    static void check(String name, boolean[] got, boolean[] want) {
        if (Arrays.equals(got, want)) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name + "\n   got:  " + Arrays.toString(got) + "\n   want: " + Arrays.toString(want));
        }
    }

    public static void main(String[] args) {
        // Official examples
        check("example 1", validateMessageRecords(new String[]{
                "2026-01-17T10:00:00Z\talice\tmessage\tfile-1\tready\thello",
                "2026-01-17T10:01:00Z\t\tmessage\tfile-2\tready\thi",
                "2026-01-17T10:02:00Z\tbob\tmessage\tfile-3\tready"}),
                new boolean[]{true, false, false});
        check("example 2", validateMessageRecords(new String[]{
                "ignored\tann\ttype\tpath\tok\tnote",
                "ignored\tann\ttype\tpath\t   \tnote"}),
                new boolean[]{true, false});

        // Extra edge cases
        check("empty LAST field is caught (needs split -1)",
                validateMessageRecords(new String[]{"t\ta\tb\tc\td\t"}), new boolean[]{false});
        check("six record fields is too many",
                validateMessageRecords(new String[]{"t\ta\tb\tc\td\te\tf"}), new boolean[]{false});
        check("spaces around values are fine",
                validateMessageRecords(new String[]{"t\t ann \t type\tpath \tok\t note"}), new boolean[]{true});
        check("commas are just text, not separators",
                validateMessageRecords(new String[]{"t\ta,b\tc\td\te\tf"}), new boolean[]{true});
        check("no tabs at all",
                validateMessageRecords(new String[]{"just one field", ""}), new boolean[]{false, false});
        check("empty prefix is allowed (never validated)",
                validateMessageRecords(new String[]{"\ta\tb\tc\td\te"}), new boolean[]{true});

        System.out.println(passed + " passed, " + failed + " failed");
    }
}
