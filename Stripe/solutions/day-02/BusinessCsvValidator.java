import java.util.*;

// Day 2 · Stripe phone screen · "Validate Six-Column Business CSV Rows"
// https://www.fastprep.io/problems/stripe-business-csv-rule-validator
//
// QUESTION
// rows[0] is a six-column header. Validate every later comma-separated row and
// return one label per data row. Fields contain no commas, quotes or escapes.
// Apply these rules IN ORDER and report only the FIRST failure:
//   RULE_1: exactly six trimmed fields, each non-empty.
//   RULE_2: the trimmed fifth field has length 5 to 31 (inclusive).
//   RULE_3: no whitespace-separated word in the second field is (case-insensitively)
//           in forbiddenWords.
//   RULE_4: take the distinct lower-case words of field two and remove the
//           ignoreWords (case-insensitive). At least half of the remaining words,
//           rounded UP, must appear among the distinct lower-case, non-ignored
//           words of field four or field five. If no word remains from field two,
//           this rule fails.
// Return "VALID" or "INVALID:RULE_X" for each data row.
//
// Run:  java BusinessCsvValidator.java
public class BusinessCsvValidator {

    public static String[] validateBusinessRows(String[] rows, String[] forbiddenWords, String[] ignoreWords) {
        // Put the word lists into lower-case sets once, up front.
        // A Set answers "is this word in the list?" quickly, and lower-casing
        // everything here makes every later comparison case-insensitive.
        Set<String> forbidden = toLowerCaseSet(forbiddenWords);
        Set<String> ignored = toLowerCaseSet(ignoreWords);

        // One answer per DATA row. rows[0] is the header, so there are rows.length - 1 answers.
        String[] results = new String[rows.length - 1];

        // Start at index 1 to skip the header.
        for (int i = 1; i < rows.length; i++) {
            results[i - 1] = validateRow(rows[i], forbidden, ignored);
        }
        return results;
    }

    // Checks one row against the four rules, in order, and stops at the first failure.
    private static String validateRow(String row, Set<String> forbidden, Set<String> ignored) {
        // split(",", -1): the -1 keeps EMPTY fields at the end of the line.
        // Without it, "a,b,c,d,e," would quietly become 5 fields instead of 6.
        String[] parts = row.split(",", -1);

        // ---------- RULE_1: exactly six fields, none empty after trimming ----------
        if (parts.length != 6) {
            return "INVALID:RULE_1";
        }
        String[] fields = new String[6];
        for (int j = 0; j < 6; j++) {
            fields[j] = parts[j].trim();
            if (fields[j].isEmpty()) {
                return "INVALID:RULE_1";
            }
        }

        // Give the fields we use readable names (arrays count from 0, so field two is index 1).
        String fieldTwo = fields[1];
        String fieldFour = fields[3];
        String fieldFive = fields[4];

        // ---------- RULE_2: fifth field length between 5 and 31, inclusive ----------
        int length = fieldFive.length();
        if (length < 5 || length > 31) {
            return "INVALID:RULE_2";
        }

        // ---------- RULE_3: no forbidden word in field two ----------
        String[] fieldTwoWords = splitIntoWords(fieldTwo);
        for (String word : fieldTwoWords) {
            if (forbidden.contains(word.toLowerCase())) {
                return "INVALID:RULE_3";
            }
        }

        // ---------- RULE_4: enough overlap between field two and fields four/five ----------
        // Step 1: the distinct, lower-case, non-ignored words of field two.
        Set<String> nameWords = distinctNonIgnoredWords(fieldTwo, ignored);
        if (nameWords.isEmpty()) {
            return "INVALID:RULE_4";   // nothing left to compare
        }

        // Step 2: all distinct, lower-case, non-ignored words of field four AND field five together.
        Set<String> otherWords = distinctNonIgnoredWords(fieldFour, ignored);
        otherWords.addAll(distinctNonIgnoredWords(fieldFive, ignored));

        // Step 3: count how many name words also appear in the other fields.
        int matches = 0;
        for (String word : nameWords) {
            if (otherWords.contains(word)) {
                matches++;
            }
        }

        // Step 4: "at least half, rounded up". For whole numbers, (n + 1) / 2 is n/2 rounded up:
        //   n = 1 -> 1,  n = 2 -> 1,  n = 3 -> 2,  n = 4 -> 2
        int needed = (nameWords.size() + 1) / 2;
        if (matches < needed) {
            return "INVALID:RULE_4";
        }

        return "VALID";
    }

    // Splits a trimmed field on runs of whitespace: "Acme   LLC" -> ["Acme", "LLC"].
    // "\\s+" is a regex meaning "one or more whitespace characters".
    private static String[] splitIntoWords(String text) {
        return text.trim().split("\\s+");
    }

    // The distinct lower-case words of a field, leaving out ignored words.
    // A Set removes duplicates automatically ("LLC LLC" -> one "llc").
    private static Set<String> distinctNonIgnoredWords(String text, Set<String> ignored) {
        Set<String> words = new HashSet<>();
        for (String word : splitIntoWords(text)) {
            String lower = word.toLowerCase();
            if (!ignored.contains(lower)) {
                words.add(lower);
            }
        }
        return words;
    }

    private static Set<String> toLowerCaseSet(String[] words) {
        Set<String> set = new HashSet<>();
        for (String word : words) {
            set.add(word.trim().toLowerCase());
        }
        return set;
    }

    // ------------------------------- tests -------------------------------

    static int passed = 0, failed = 0;

    static void check(String name, String[] got, String[] want) {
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
                validateBusinessRows(
                        new String[]{"id,name,type,description,code,status",
                                "1,Acme LLC,vendor,Acme services,12345,active",
                                "2,Bad Corp,vendor,Other,12345,active"},
                        new String[]{"bad"}, new String[]{"llc", "corp"}),
                new String[]{"VALID", "INVALID:RULE_3"});
        check("example 2",
                validateBusinessRows(
                        new String[]{"h1,h2,h3,h4,h5,h6",
                                "1,Alpha Beta,x,beta market,alpha,ok",
                                "1,Alpha Beta,x,none,alpha,ok",
                                "1,,x,a,12345,ok"},
                        new String[]{}, new String[]{}),
                new String[]{"VALID", "VALID", "INVALID:RULE_1"});
        check("example 3",
                validateBusinessRows(new String[]{"a,b,c,d,e,f", "1,LLC LLC,x,llc,llc12,ok"},
                        new String[]{}, new String[]{"llc"}),
                new String[]{"INVALID:RULE_4"});

        // Extra edge cases
        String header = "a,b,c,d,e,f";
        check("trailing empty field is caught (needs split -1)",
                validateBusinessRows(new String[]{header, "1,Acme,x,acme,12345,"}, new String[]{}, new String[]{}),
                new String[]{"INVALID:RULE_1"});
        check("seven fields",
                validateBusinessRows(new String[]{header, "1,Acme,x,acme,12345,ok,extra"}, new String[]{}, new String[]{}),
                new String[]{"INVALID:RULE_1"});
        check("whitespace-only field is empty",
                validateBusinessRows(new String[]{header, "1,Acme,  ,acme,12345,ok"}, new String[]{}, new String[]{}),
                new String[]{"INVALID:RULE_1"});
        check("fifth field length 4 and 32 fail, 5 and 31 pass",
                validateBusinessRows(new String[]{header,
                                "1,Acme,x,acme,1234,ok",
                                "1,Acme,x,acme,12345678901234567890123456789012,ok",
                                "1,Acme,x,acme,12345,ok",
                                "1,Acme,x,acme,1234567890123456789012345678901,ok"},
                        new String[]{}, new String[]{}),
                new String[]{"INVALID:RULE_2", "INVALID:RULE_2", "VALID", "VALID"});
        check("rule order: RULE_2 reported before RULE_3",
                validateBusinessRows(new String[]{header, "1,Bad Name,x,name,1234,ok"}, new String[]{"BAD"}, new String[]{}),
                new String[]{"INVALID:RULE_2"});
        check("forbidden check is case-insensitive",
                validateBusinessRows(new String[]{header, "1,Very BAD Shop,x,shop,12345,ok"}, new String[]{"bad"}, new String[]{}),
                new String[]{"INVALID:RULE_3"});
        check("3 words need 2 matches (half rounded up)",
                validateBusinessRows(new String[]{header,
                                "1,Red Blue Green,x,red,12345,ok",
                                "1,Red Blue Green,x,red blue,12345,ok"},
                        new String[]{}, new String[]{}),
                new String[]{"INVALID:RULE_4", "VALID"});
        check("ignored words don't count as matches in field four",
                validateBusinessRows(new String[]{header, "1,Acme Inc,x,inc,12345,ok"}, new String[]{}, new String[]{"INC"}),
                new String[]{"INVALID:RULE_4"});
        check("header only -> no answers",
                validateBusinessRows(new String[]{header}, new String[]{}, new String[]{}),
                new String[]{});

        System.out.println(passed + " passed, " + failed + " failed");
    }
}
