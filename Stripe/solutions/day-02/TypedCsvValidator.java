import java.util.*;

// Day 2 · Stripe phone screen · "Validate Typed CSV Records"
// https://www.fastprep.io/problems/stripe-csv-data-validator
//
// QUESTION
// Validate CSV records that are already split into fields. columnTypes describes
// the columns in order, and required[i] says whether column i must be non-empty.
// Each NON-EMPTY field must follow its declared type:
//   STRING : any printable ASCII string
//   INTEGER: an optional leading minus sign, then one or more digits
//   DECIMAL: an optional leading minus sign, one or more digits, then optionally
//            a decimal point followed by one or more digits (no exponents)
//   BOOLEAN: exactly "true" or "false"
// A record is valid exactly when it has the same number of fields as columnTypes,
// every required field is non-empty, and every non-empty field matches its type.
// An empty OPTIONAL field is valid without any type check.
// Return one boolean per record, in input order.
//
// Run:  java TypedCsvValidator.java
public class TypedCsvValidator {

    public static boolean[] validateCsvRecords(String[] columnTypes, boolean[] required, String[][] records) {
        boolean[] results = new boolean[records.length];
        for (int i = 0; i < records.length; i++) {
            results[i] = isValidRecord(columnTypes, required, records[i]);
        }
        return results;
    }

    private static boolean isValidRecord(String[] columnTypes, boolean[] required, String[] record) {
        // Wrong number of fields: invalid straight away.
        if (record.length != columnTypes.length) {
            return false;
        }

        for (int col = 0; col < record.length; col++) {
            String value = record[col];

            if (value.isEmpty()) {
                // An empty field is only OK when the column is optional.
                if (required[col]) {
                    return false;
                }
                continue;   // optional and empty: nothing to type-check
            }

            if (!matchesType(columnTypes[col], value)) {
                return false;
            }
        }
        return true;
    }

    // Sends the value to the right checker for its column type.
    private static boolean matchesType(String type, String value) {
        if (type.equals("STRING")) {
            return isPrintableAscii(value);
        } else if (type.equals("INTEGER")) {
            return isInteger(value);
        } else if (type.equals("DECIMAL")) {
            return isDecimal(value);
        } else if (type.equals("BOOLEAN")) {
            return value.equals("true") || value.equals("false");
        }
        return false;   // unknown type name: treat as invalid
    }

    // Printable ASCII = character codes 32 (space) to 126 (~).
    private static boolean isPrintableAscii(String value) {
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c < 32 || c > 126) {
                return false;
            }
        }
        return true;
    }

    // INTEGER: optional '-', then AT LEAST ONE digit, and nothing else.
    // We check character by character instead of calling Integer.parseInt, because
    // parseInt would also accept "+5" and would throw on numbers too big for an int.
    private static boolean isInteger(String value) {
        int i = 0;
        if (value.charAt(0) == '-') {
            i = 1;                       // skip the minus sign
        }
        return isAllDigits(value, i, value.length());
    }

    // DECIMAL: optional '-', digits, then optionally '.' followed by digits.
    //   "12.50" yes, "-3" yes, ".5" no (no digit before the point), "5." no, "1e3" no
    private static boolean isDecimal(String value) {
        int start = 0;
        if (value.charAt(0) == '-') {
            start = 1;
        }

        int dot = value.indexOf('.');
        if (dot == -1) {
            // No decimal point: it must look like a whole number.
            return isAllDigits(value, start, value.length());
        }

        // There is a decimal point: digits before it AND digits after it.
        // (A second '.' would land in the "after" part and fail the digit check.)
        return isAllDigits(value, start, dot) && isAllDigits(value, dot + 1, value.length());
    }

    // True when value[from .. to-1] is non-empty and every character is 0-9.
    private static boolean isAllDigits(String value, int from, int to) {
        if (from >= to) {
            return false;                // empty range: "one or more digits" not met
        }
        for (int i = from; i < to; i++) {
            char c = value.charAt(i);
            if (c < '0' || c > '9') {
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
        check("example 1",
                validateCsvRecords(new String[]{"INTEGER", "STRING", "BOOLEAN"}, new boolean[]{true, true, false},
                        new String[][]{{"42", "alice", "true"}, {"-7", "", "false"}, {"1", "bob", ""}, {"3.5", "eve", "true"}}),
                new boolean[]{true, false, true, false});
        check("example 2",
                validateCsvRecords(new String[]{"DECIMAL", "INTEGER"}, new boolean[]{true, false},
                        new String[][]{{"12.50", "7"}, {"-3", ""}, {".5", "2"}, {"1e3", "4"}, {"5", "2.0"}}),
                new boolean[]{true, true, false, false, false});

        // Extra edge cases
        String[] oneInt = {"INTEGER"};
        boolean[] req = {true};
        check("integer edge cases: '-', '+5', '--1', '007', huge",
                validateCsvRecords(oneInt, req, new String[][]{{"-"}, {"+5"}, {"--1"}, {"007"}, {"99999999999999999999"}}),
                new boolean[]{false, false, false, true, true});
        check("decimal edge cases: '5.', '1.2.3', '-0.5', '-.5', '10'",
                validateCsvRecords(new String[]{"DECIMAL"}, req, new String[][]{{"5."}, {"1.2.3"}, {"-0.5"}, {"-.5"}, {"10"}}),
                new boolean[]{false, false, true, false, true});
        check("boolean is case-sensitive",
                validateCsvRecords(new String[]{"BOOLEAN"}, req, new String[][]{{"true"}, {"True"}, {"FALSE"}, {"yes"}}),
                new boolean[]{true, false, false, false});
        check("wrong field count",
                validateCsvRecords(new String[]{"STRING", "STRING"}, new boolean[]{false, false}, new String[][]{{"a"}, {"a", "b", "c"}, {"", ""}}),
                new boolean[]{false, false, true});
        check("string with a tab is not printable ASCII",
                validateCsvRecords(new String[]{"STRING"}, req, new String[][]{{"has\ttab"}, {"fine text!"}}),
                new boolean[]{false, true});

        System.out.println(passed + " passed, " + failed + " failed");
    }
}
