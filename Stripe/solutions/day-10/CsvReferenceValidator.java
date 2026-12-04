import java.util.*;

/*
 * Running example used in every comment below (official example 1):
 *
 *   lines          = "id,parent,label", "A,A,Alpha", "B,A,Beta", "C,Z,Gamma",
 *                    "D,,Missing", "E,B, Epsilon ", "broken,row"
 *   referenceRules = [parent, id]                  (parent must be some valid row's id)
 *   dependencies   = [label, parent], [parent, id]  (column arrows: no cycle allowed)
 *   output         = "Alpha", "Beta", "Epsilon"
 */
public class CsvReferenceValidator {

    public static String[] validateCsv(String[] lines, String[][] referenceRules, String[][] dependencies) {
        String[] empty = new String[0];

        // ---------- Step 1: check the header ----------
        // Input:  "id,parent,label"
        // Output: columnIndex {id -> 0, parent -> 1, label -> 2}
        // Why:    rules name columns by header text; this map turns a name into a cell position
        if (lines.length == 0) {
            return empty;
        }
        String[] header = splitAndTrim(lines[0]);
        if (header.length < 3) {
            return empty;
        }
        HashMap<String, Integer> columnIndex = new HashMap<>();
        for (int i = 0; i < header.length; i++) {
            if (header[i].isEmpty() || columnIndex.containsKey(header[i])) {
                return empty;                            // empty or duplicate header name
            }
            columnIndex.put(header[i], i);
        }

        // ---------- Step 2: every rule and dependency must name a real column ----------
        // Input:  rule [parent, id], deps [label, parent], [parent, id]
        // Output: all known -> keep going
        // Why:    an unknown name means the whole document is rejected
        for (String[] rule : referenceRules) {
            if (!columnIndex.containsKey(rule[0]) || !columnIndex.containsKey(rule[1])) {
                return empty;
            }
        }
        for (String[] dep : dependencies) {
            if (!columnIndex.containsKey(dep[0]) || !columnIndex.containsKey(dep[1])) {
                return empty;
            }
        }

        // ---------- Step 3: the column dependency graph must have no cycle ----------
        // Input:  label -> parent, parent -> id
        // Output: edges {label -> [parent], parent -> [id]}, no cycle -> keep going
        // Why:    a cycle (a -> b -> a, or a -> a) means the whole document is rejected
        HashMap<String, List<String>> edges = new HashMap<>();
        for (String[] dep : dependencies) {
            if (!edges.containsKey(dep[0])) {
                edges.put(dep[0], new ArrayList<>());
            }
            edges.get(dep[0]).add(dep[1]);
        }
        HashMap<String, Integer> state = new HashMap<>();   // missing = not seen, 1 = in progress, 2 = done
        for (String column : header) {                       // start from EVERY column: catches unused parts too
            if (hasCycle(column, edges, state)) {
                return empty;
            }
        }

        // ---------- Step 4: keep only structurally valid rows ----------
        // Input:  "A,A,Alpha", "D,,Missing", "E,B, Epsilon ", "broken,row"
        // Output: validRows [[A,A,Alpha], [B,A,Beta], [C,Z,Gamma], [E,B,Epsilon]]
        // Why:    wrong cell count or any empty cell -> skip the row (not the whole document)
        List<String[]> validRows = new ArrayList<>();
        for (int i = 1; i < lines.length; i++) {
            String[] cells = splitAndTrim(lines[i]);
            if (cells.length != header.length) {
                continue;
            }
            boolean allFilled = true;
            for (String cell : cells) {
                if (cell.isEmpty()) {
                    allFilled = false;
                }
            }
            if (allFilled) {
                validRows.add(cells);
            }
        }

        // ---------- Step 5: one snapshot set of target values per rule ----------
        // Input:  rule [parent, id]
        // Output: targetSets [ {A, B, C, E} ]   (every valid row's id, even C, which fails later)
        // Why:    built ONCE from all valid rows, so membership is a fast, fixed lookup
        List<HashSet<String>> targetSets = new ArrayList<>();
        for (String[] rule : referenceRules) {
            int target = columnIndex.get(rule[1]);
            HashSet<String> values = new HashSet<>();
            for (String[] row : validRows) {
                values.add(row[target]);
            }
            targetSets.add(values);
        }

        // ---------- Step 6: a row is accepted when it passes EVERY rule ----------
        // Input:  [C,Z,Gamma]: parent Z in {A,B,C,E}?  no  -> rejected
        //         [E,B,Epsilon]: parent B in {A,B,C,E}? yes -> output "Epsilon"
        // Why:    the answer is the third cell of each accepted row, in input order
        List<String> output = new ArrayList<>();
        for (String[] row : validRows) {
            boolean passesAll = true;
            for (int r = 0; r < referenceRules.length; r++) {
                int source = columnIndex.get(referenceRules[r][0]);
                if (!targetSets.get(r).contains(row[source])) {
                    passesAll = false;
                }
            }
            if (passesAll) {
                output.add(row[2]);
            }
        }
        return output.toArray(new String[0]);
    }

    // Input:  " E,B, Epsilon "   Output: ["E", "B", "Epsilon"]
    // Why:    -1 keeps empty cells ("D,," -> 3 cells, not 1); trim removes the surrounding spaces
    private static String[] splitAndTrim(String line) {
        String[] cells = line.split(",", -1);
        for (int i = 0; i < cells.length; i++) {
            cells[i] = cells[i].trim();
        }
        return cells;
    }

    // Depth-first walk along the dependency arrows.
    // Input:  a, with edges {a -> [b], b -> [a]}
    // Output: true (we reach a again while a is still "in progress")
    // Why:    reaching a column that is still in progress means we walked in a circle
    private static boolean hasCycle(String column, HashMap<String, List<String>> edges, HashMap<String, Integer> state) {
        Integer s = state.get(column);
        if (s != null && s == 1) {
            return true;                  // still in progress: a circle
        }
        if (s != null && s == 2) {
            return false;                 // already fully checked, no circle through here
        }
        state.put(column, 1);             // in progress
        List<String> next = edges.get(column);
        if (next != null) {
            for (String n : next) {
                if (hasCycle(n, edges, state)) {
                    return true;
                }
            }
        }
        state.put(column, 2);             // done
        return false;
    }

    // ===== Tests (not part of the solution) =====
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

    static String[][] pairs(String... s) {
        String[][] out = new String[s.length / 2][];
        for (int i = 0; i < s.length; i += 2) out[i / 2] = new String[]{s[i], s[i + 1]};
        return out;
    }

    public static void main(String[] args) {
        check("official example 1", validateCsv(new String[]{"id,parent,label", "A,A,Alpha", "B,A,Beta", "C,Z,Gamma",
                "D,,Missing", "E,B, Epsilon ", "broken,row"}, pairs("parent", "id"), pairs("label", "parent", "parent", "id")),
                new String[]{"Alpha", "Beta", "Epsilon"});
        check("official example 2 (cycle)", validateCsv(new String[]{"a,b,c", "x,y,z"}, pairs(), pairs("a", "b", "b", "a")),
                new String[]{});
        check("official example 3 (snapshot)", validateCsv(new String[]{"left,right,out", "a,b,keep", "b,z,drop"},
                pairs("right", "left"), pairs()), new String[]{"keep"});

        // Extra edge cases
        check("empty document", validateCsv(new String[]{}, pairs(), pairs()), new String[]{});
        check("header with 2 cells", validateCsv(new String[]{"a,b", "1,2"}, pairs(), pairs()), new String[]{});
        check("empty header name", validateCsv(new String[]{"a, ,c", "1,2,3"}, pairs(), pairs()), new String[]{});
        check("duplicate header after trim", validateCsv(new String[]{"a, a ,c", "1,2,3"}, pairs(), pairs()), new String[]{});
        check("header names are trimmed", validateCsv(new String[]{" a , b ,c", "1,2,3"}, pairs("a", "b"), pairs()),
                new String[]{});
        check("trimmed header used by rules", validateCsv(new String[]{" a , b ,c", "1,1,ok"}, pairs("a", "b"), pairs()),
                new String[]{"ok"});
        check("unknown column in a rule", validateCsv(new String[]{"a,b,c", "1,1,ok"}, pairs("a", "Z"), pairs()),
                new String[]{});
        check("rule names are case-sensitive", validateCsv(new String[]{"a,b,c", "1,1,ok"}, pairs("A", "b"), pairs()),
                new String[]{});
        check("unknown column in a dependency", validateCsv(new String[]{"a,b,c", "1,1,ok"}, pairs(), pairs("a", "nope")),
                new String[]{});
        check("self-loop is a cycle", validateCsv(new String[]{"a,b,c", "1,1,ok"}, pairs(), pairs("c", "c")), new String[]{});
        check("cycle in an unused component", validateCsv(new String[]{"a,b,c,d", "1,1,ok,4"}, pairs("a", "b"),
                pairs("c", "d", "d", "c")), new String[]{});
        check("diamond is not a cycle", validateCsv(new String[]{"a,b,c,d", "1,1,ok,4"}, pairs(),
                pairs("a", "b", "a", "c", "b", "d", "c", "d")), new String[]{"ok"});
        check("row must pass every rule", validateCsv(new String[]{"a,b,c", "1,1,x", "2,9,y", "1,2,z"},
                pairs("a", "b", "b", "a"), pairs()), new String[]{"x", "z"});
        check("duplicate outputs kept, repeated pairs fine", validateCsv(new String[]{"a,b,c", "1,1,same", "1,1,same"},
                pairs("a", "b", "a", "b"), pairs("a", "b", "a", "b")), new String[]{"same", "same"});
        check("extra cell or trailing comma -> row skipped", validateCsv(new String[]{"a,b,c", "1,2,3,4", "1,2,", "1,2,ok"},
                pairs(), pairs()), new String[]{"ok"});
        check("header only", validateCsv(new String[]{"a,b,c"}, pairs(), pairs()), new String[]{});

        System.out.println(passed + " passed, " + failed + " failed");
    }
}
