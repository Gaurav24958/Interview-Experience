import java.util.*;

/*
 * Running example used in every comment below (official example 1):
 *
 *   lines  = "2026-01-03,subtask,s2,t1,review"
 *            "2026-01-02,task,t2,ship"
 *            "2026-01-01,task,t1,build"
 *            "2026-01-02,subtask,s1,t1,code"
 *   output = "build", "|- code", "\- review", "ship"
 */
public class TaskHierarchy {

    public static String[] printTaskHierarchy(String[] lines) {
        // tasks:     "date,taskId" -> taskId     (TreeMap = always sorted by date, then id)
        // taskNames: taskId -> name              ("t1" -> "build")
        // subtasks:  parentId -> ("date,subId" -> name)   (inner TreeMap = children sorted too)
        TreeMap<String, String> tasks = new TreeMap<>();
        HashMap<String, String> taskNames = new HashMap<>();
        HashMap<String, TreeMap<String, String>> subtasks = new HashMap<>();

        // ---------- Step 1: read ALL lines first (a subtask can come before its parent) ----------
        for (String line : lines) {
            String[] f = line.split(",");        // commas only: names contain spaces
            String date = f[0];
            String id = f[2];
            if (f[1].equals("task")) {
                // Input:  "2026-01-01,task,t1,build"
                // Output: tasks {"2026-01-01,t1" -> t1}, taskNames {t1 -> build}
                // Why:    dates are always 10 chars, so "date,id" sorts by date first, then id
                tasks.put(date + "," + id, id);
                taskNames.put(id, f[3]);
            } else {
                // Input:  "2026-01-03,subtask,s2,t1,review"
                // Output: subtasks {t1 -> {"2026-01-03,s2" -> review}}
                // Why:    group under the parent id; the inner TreeMap sorts the children
                String parentId = f[3];
                if (!subtasks.containsKey(parentId)) {
                    subtasks.put(parentId, new TreeMap<>());
                }
                subtasks.get(parentId).put(date + "," + id, f[4]);
            }
        }

        // ---------- Step 2: walk tasks in sorted order; print each name, then its children ----------
        List<String> output = new ArrayList<>();
        for (String key : tasks.keySet()) {
            // Input:  "2026-01-01,t1"   Output: "build"   Why: task names get no marker
            String taskId = tasks.get(key);
            output.add(taskNames.get(taskId));

            TreeMap<String, String> kids = subtasks.get(taskId);
            if (kids == null) {
                continue;                               // no subtasks -> name only ("ship")
            }
            int count = 0;
            for (String kidKey : kids.keySet()) {
                count++;
                // Input:  2nd of 2 kids   Output: "\- review"   Why: the last child gets \-
                // Input:  1st of 2 kids   Output: "|- code"     Why: every other child gets |-
                if (count == kids.size()) {
                    output.add("\\- " + kids.get(kidKey));
                } else {
                    output.add("|- " + kids.get(kidKey));
                }
            }
        }
        return output.toArray(new String[0]);
    }

    // ===== Interview version: no function stub, so read stdin until EOF =====
    // Run:  java TaskHierarchy.java < input.txt     (or type lines, then Ctrl+D)
    // Run the tests instead:  java TaskHierarchy.java test
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("test")) {
            runTests();
            return;
        }
        Scanner scanner = new Scanner(System.in);
        List<String> lines = new ArrayList<>();
        while (scanner.hasNextLine()) {          // false once the input ends (EOF)
            String line = scanner.nextLine();    // nextLine, not next: names contain spaces
            if (line.isEmpty()) {
                continue;
            }
            lines.add(line);
        }
        for (String out : printTaskHierarchy(lines.toArray(new String[0]))) {
            System.out.println(out);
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

    static void runTests() {
        check("official example 1", printTaskHierarchy(new String[]{"2026-01-03,subtask,s2,t1,review",
                "2026-01-02,task,t2,ship", "2026-01-01,task,t1,build", "2026-01-02,subtask,s1,t1,code"}),
                new String[]{"build", "|- code", "\\- review", "ship"});
        check("official example 2", printTaskHierarchy(new String[]{"2026-02-01,task,b,Beta",
                "2026-02-01,subtask,x2,a,write tests", "2026-02-01,task,a,Alpha", "2026-02-01,subtask,x1,a,draft spec",
                "2026-02-03,subtask,y1,b,deploy"}),
                new String[]{"Alpha", "|- draft spec", "\\- write tests", "Beta", "\\- deploy"});
        check("ids compare as text: t10 before t2", printTaskHierarchy(new String[]{"2026-01-01,task,t2,Two",
                "2026-01-01,task,t10,Ten", "2026-01-01,subtask,s,t10,only kid"}), new String[]{"Ten", "\\- only kid", "Two"});
        check("date beats id", printTaskHierarchy(new String[]{"2026-05-02,task,a,Later", "2026-05-01,task,z,Earlier"}),
                new String[]{"Earlier", "Later"});
        check("subtasks before their parent, three children", printTaskHierarchy(new String[]{"2026-01-03,subtask,c,p,third",
                "2026-01-01,subtask,a,p,first", "2026-01-02,subtask,b,p,second", "2026-01-01,task,p,Parent"}),
                new String[]{"Parent", "|- first", "|- second", "\\- third"});
        check("empty input", printTaskHierarchy(new String[]{}), new String[]{});
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
