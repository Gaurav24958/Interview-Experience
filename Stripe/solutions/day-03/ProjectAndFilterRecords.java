import java.util.*;

// Day 3 · Stripe phone screen · "Project and Filter Structured Records"
// https://www.fastprep.io/problems/stripe-project-and-filter-structured-records
//
// QUESTION
// You get a schema fieldNames and records, where records[i][j] is the value of
// field fieldNames[j]. A request lists selectedFields (the output columns, in
// order) and filters: each filter is [fieldName, expectedValue]. A record matches
// only when ALL filters equal the record's values (case-sensitive).
// First validate every selected field name and every filter field name. If any
// is not in fieldNames, return exactly [["INVALID"]]. Otherwise return one
// projected row per matching record: keep record order, and put each row's
// values in selectedFields order. No filters = every record matches.
// A valid request with no matches returns an empty array.
//
// Run:  java ProjectAndFilterRecords.java
public class ProjectAndFilterRecords {

    public static String[][] projectAndFilterRecords(String[] fieldNames, String[][] records,
                                                     String[] selectedFields, String[][] filters) {
        // ---------- Step 1: field name -> column position ----------
        // e.g. {"name"=0, "email"=1, "country"=2}. This lets us find a column in one
        // lookup instead of searching through fieldNames every time.
        Map<String, Integer> columnOf = new HashMap<>();
        for (int j = 0; j < fieldNames.length; j++) {
            columnOf.put(fieldNames[j], j);
        }

        // ---------- Step 2: validate EVERYTHING before touching any record ----------
        // Turn each selected field name into its column number.
        int[] selectedColumns = new int[selectedFields.length];
        for (int k = 0; k < selectedFields.length; k++) {
            Integer column = columnOf.get(selectedFields[k]);   // null if the name doesn't exist
            if (column == null) {
                return invalidResult();
            }
            selectedColumns[k] = column;
        }

        // Do the same for each filter's field name, and remember the value it wants.
        int[] filterColumns = new int[filters.length];
        String[] filterValues = new String[filters.length];
        for (int f = 0; f < filters.length; f++) {
            Integer column = columnOf.get(filters[f][0]);
            if (column == null) {
                return invalidResult();
            }
            filterColumns[f] = column;
            filterValues[f] = filters[f][1];
        }

        // ---------- Step 3: keep matching records, projected ----------
        // We don't know in advance how many records will match, so collect rows
        // in a growable List first and turn it into an array at the end.
        List<String[]> output = new ArrayList<>();
        for (String[] record : records) {
            if (matchesAllFilters(record, filterColumns, filterValues)) {
                output.add(project(record, selectedColumns));
            }
        }
        return output.toArray(new String[0][]);
    }

    // True when the record has the expected value in every filtered column.
    // With zero filters the loop never runs, so every record matches.
    private static boolean matchesAllFilters(String[] record, int[] filterColumns, String[] filterValues) {
        for (int f = 0; f < filterColumns.length; f++) {
            // equals (not ==) compares the text. It is case-sensitive: "US" is not "us".
            if (!record[filterColumns[f]].equals(filterValues[f])) {
                return false;
            }
        }
        return true;
    }

    // Builds the output row: the record's values for the selected columns, in selected order.
    private static String[] project(String[] record, int[] selectedColumns) {
        String[] row = new String[selectedColumns.length];
        for (int k = 0; k < selectedColumns.length; k++) {
            row[k] = record[selectedColumns[k]];
        }
        return row;
    }

    private static String[][] invalidResult() {
        return new String[][]{{"INVALID"}};
    }

    // ------------------------------- tests -------------------------------

    static int passed = 0, failed = 0;

    static void check(String name, String[][] got, String[][] want) {
        if (Arrays.deepEquals(got, want)) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name + "\n   got:  " + Arrays.deepToString(got) + "\n   want: " + Arrays.deepToString(want));
        }
    }

    public static void main(String[] args) {
        // Official examples
        String[] schema1 = {"name", "email", "country", "tier"};
        String[][] people = {
                {"Ada", "ada@example.com", "US", "pro"},
                {"Ben", "ben@example.com", "CA", "pro"},
                {"Cy", "cy@example.com", "US", "basic"}};
        check("example 1",
                projectAndFilterRecords(schema1, people, new String[]{"name", "email"},
                        new String[][]{{"country", "US"}, {"tier", "pro"}}),
                new String[][]{{"Ada", "ada@example.com"}});
        String[] schema2 = {"name", "team"};
        check("example 2",
                projectAndFilterRecords(schema2, new String[][]{{"Ana", "risk"}, {"Bo", "core"}},
                        new String[]{"team", "name"}, new String[][]{}),
                new String[][]{{"risk", "Ana"}, {"core", "Bo"}});
        check("example 3",
                projectAndFilterRecords(schema2, new String[][]{{"Ana", "risk"}},
                        new String[]{"name"}, new String[][]{{"country", "US"}}),
                new String[][]{{"INVALID"}});

        // Extra edge cases
        check("unknown SELECTED field is invalid too",
                projectAndFilterRecords(schema1, people, new String[]{"name", "phone"}, new String[][]{}),
                new String[][]{{"INVALID"}});
        check("invalid even when there are no records",
                projectAndFilterRecords(schema1, new String[][]{}, new String[]{"nope"}, new String[][]{}),
                new String[][]{{"INVALID"}});
        check("valid request, no matches -> empty",
                projectAndFilterRecords(schema1, people, new String[]{"name"}, new String[][]{{"country", "FR"}}),
                new String[][]{});
        check("comparison is case-sensitive",
                projectAndFilterRecords(schema1, people, new String[]{"name"}, new String[][]{{"country", "us"}}),
                new String[][]{});
        check("field names are case-sensitive",
                projectAndFilterRecords(schema1, people, new String[]{"Name"}, new String[][]{}),
                new String[][]{{"INVALID"}});
        check("same field filtered twice with different values -> no match",
                projectAndFilterRecords(schema1, people, new String[]{"name"}, new String[][]{{"tier", "pro"}, {"tier", "basic"}}),
                new String[][]{});
        check("filter on a field that isn't selected; keep record order",
                projectAndFilterRecords(schema1, people, new String[]{"tier", "name"}, new String[][]{{"country", "US"}}),
                new String[][]{{"pro", "Ada"}, {"basic", "Cy"}});

        System.out.println(passed + " passed, " + failed + " failed");
    }
}
