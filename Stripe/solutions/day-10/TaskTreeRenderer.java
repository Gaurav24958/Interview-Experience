import java.util.*;

/*
 * Running example used in every comment below (official example 2):
 *
 *   rows   = "01/01/2025,task,T1,plan launch"
 *            "01/01/2025,subtask,T1,T2,write brief"
 *            "01/01/2025,subtask,T1,T3,build demo"
 *            "01/01/2025,subtask,T3,T4,record video"
 *            "01/01/2025,task,T5,review metrics"
 *   output = "T1 plan launch", "|- T2 write brief", "\- T3 build demo",
 *            "  \- T4 record video", "T5 review metrics"
 */
public class TaskTreeRenderer {

    public static String[] renderTaskTree(String[] rows) {
        // names:    taskId -> taskName                 ("T3" -> "build demo")
        // children: parentId -> its children, in input order  ("T1" -> [T2, T3])
        // roots:    root task ids, in input order      ([T1, T5])
        HashMap<String, String> names = new HashMap<>();
        HashMap<String, List<String>> children = new HashMap<>();
        List<String> roots = new ArrayList<>();

        // ---------- Step 1: read every row into the three structures ----------
        for (String row : rows) {
            String[] f = row.split(",");
            if (f[1].equals("task")) {
                // Input:  "01/01/2025,task,T1,plan launch"
                // Output: names {T1 -> plan launch}, roots [T1]
                // Why:    a root has no parent, so it goes in the roots list
                String id = f[2];
                names.put(id, f[3]);
                roots.add(id);
            } else {
                // Input:  "01/01/2025,subtask,T1,T3,build demo"
                // Output: names {T3 -> build demo}, children {T1 -> [T2, T3]}
                // Why:    the parent comes FIRST (f[2]), the child id second (f[3])
                String parent = f[2];
                String id = f[3];
                names.put(id, f[4]);
                if (!children.containsKey(parent)) {
                    children.put(parent, new ArrayList<>());
                }
                children.get(parent).add(id);
            }
        }

        // ---------- Step 2: print each root, then its whole subtree ----------
        List<String> output = new ArrayList<>();
        for (String root : roots) {
            // Input:  T1   Output: "T1 plan launch"   Why: roots have no marker, no indent
            output.add(root + " " + names.get(root));
            printChildren(root, 0, names, children, output);
        }
        return output.toArray(new String[0]);
    }

    // Prints every child of `parent`, and (by calling itself) every grandchild below it.
    // Input:  parent = T1, indent = 0
    // Output: adds "|- T2 write brief", "\- T3 build demo", "  \- T4 record video"
    // Why:    preorder = print a task, then finish its WHOLE subtree, then move to its next sibling
    private static void printChildren(String parent, int indent, HashMap<String, String> names,
                                      HashMap<String, List<String>> children, List<String> output) {
        List<String> kids = children.get(parent);
        if (kids == null) {
            return;                                   // stopping point: a task with no children
        }
        for (int k = 0; k < kids.size(); k++) {
            String id = kids.get(k);
            // Input:  k = 1 of 2 kids under T1   Output: "\- "   Why: T3 is T1's final child
            String symbol;
            if (k == kids.size() - 1) {
                symbol = "\\- ";
            } else {
                symbol = "|- ";
            }
            // Input:  indent 1, T4   Output: "  \- T4 record video"   Why: 2 spaces per extra level
            output.add("  ".repeat(indent) + symbol + id + " " + names.get(id));
            printChildren(id, indent + 1, names, children, output);   // go one level deeper
        }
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

    public static void main(String[] args) {
        check("official example 1", renderTaskTree(new String[]{"01/01/2025,task,T1,cook dinner",
                "01/01/2025,subtask,T1,T2,buy groceries"}), new String[]{"T1 cook dinner", "\\- T2 buy groceries"});
        check("official example 2", renderTaskTree(new String[]{"01/01/2025,task,T1,plan launch",
                "01/01/2025,subtask,T1,T2,write brief", "01/01/2025,subtask,T1,T3,build demo",
                "01/01/2025,subtask,T3,T4,record video", "01/01/2025,task,T5,review metrics"}),
                new String[]{"T1 plan launch", "|- T2 write brief", "\\- T3 build demo", "  \\- T4 record video", "T5 review metrics"});
        check("official example 3", renderTaskTree(new String[]{"2025-01-01,task,A,alpha", "2025-01-01,task,B,beta",
                "2025-01-01,subtask,B,C,gamma", "2025-01-01,subtask,B,D,delta", "2025-01-01,subtask,D,E,epsilon"}),
                new String[]{"A alpha", "B beta", "|- C gamma", "\\- D delta", "  \\- E epsilon"});

        // Extra edge cases
        check("C (child of B) prints before D (later sibling of B)", renderTaskTree(new String[]{"t,task,A,alpha",
                "t,subtask,A,B,beta", "t,subtask,B,C,gamma", "t,subtask,A,D,delta"}),
                new String[]{"A alpha", "|- B beta", "  \\- C gamma", "\\- D delta"});
        check("depth 3 indents 4 spaces", renderTaskTree(new String[]{"t,task,A,a", "t,subtask,A,B,b",
                "t,subtask,B,C,c", "t,subtask,C,D,d"}), new String[]{"A a", "\\- B b", "  \\- C c", "    \\- D d"});
        check("single root, no children", renderTaskTree(new String[]{"t,task,X,lonely task"}), new String[]{"X lonely task"});
        String[] chain = new String[201];
        chain[0] = "t,task,N0,n";
        for (int i = 1; i <= 200; i++) chain[i] = "t,subtask,N" + (i - 1) + ",N" + i + ",n";
        String[] got = renderTaskTree(chain);
        check("depth 200 chain: last line has 199*2 spaces", new String[]{got[200]},
                new String[]{"  ".repeat(199) + "\\- N200 n"});

        System.out.println(passed + " passed, " + failed + " failed");
    }
}
