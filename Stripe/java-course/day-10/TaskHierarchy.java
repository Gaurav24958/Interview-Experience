import java.util.*;

// Build a Task and Subtask Hierarchy (Stripe, FastPrep)
//
// HOW TO RUN (from this day-10 folder):
//   1) Built-in tests:      java TaskHierarchy.java test
//   2) Like the interview:  java TaskHierarchy.java < input.txt
//   3) Type it yourself:    java TaskHierarchy.java
//      then type lines and press Ctrl+D (end of input) to see the output
public class TaskHierarchy {

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("test")) {
            runTests();
            return;
        }

        // Read every line until EOF (no function stub in the interview)
        Scanner scanner = new Scanner(System.in);
        List<String> lines = new ArrayList<>();
        while (scanner.hasNextLine()) {          // false once input runs out
            String line = scanner.nextLine();    // the whole line, spaces included
            if (line.isEmpty()) continue;        // skip a stray blank line
            lines.add(line);
        }
        for (String out : solve(lines)) {
            System.out.println(out);
        }
    }

    static List<String> solve(List<String> lines) {
        // tasks:     "date,taskId" -> taskId   (TreeMap = kept sorted by date, then id)
        // taskNames: taskId -> name
        // subtasks:  parentId -> ("date,subId" -> name)   (inner TreeMap = children sorted)
        TreeMap<String, String> tasks = new TreeMap<>();
        HashMap<String, String> taskNames = new HashMap<>();
        HashMap<String, TreeMap<String, String>> subtasks = new HashMap<>();

        // Step 1: read ALL lines first (a subtask can come before its parent)
        for (String line : lines) {
            String[] f = line.split(",");        // commas only: names contain spaces
            String date = f[0];
            String id = f[2];
            if (f[1].equals("task")) {
                // Input:  "2026-01-01,task,t1,build"
                // Output: tasks {"2026-01-01,t1" -> t1}, taskNames {t1 -> build}
                tasks.put(date + "," + id, id);
                taskNames.put(id, f[3]);
            } else {
                // Input:  "2026-01-03,subtask,s2,t1,review"
                // Output: subtasks {t1 -> {"2026-01-03,s2" -> review}}
                String parentId = f[3];
                if (!subtasks.containsKey(parentId)) {
                    subtasks.put(parentId, new TreeMap<>());
                }
                subtasks.get(parentId).put(date + "," + id, f[4]);
            }
        }

        // Step 2: walk tasks in sorted order; print each name, then its children
        List<String> output = new ArrayList<>();
        for (String key : tasks.keySet()) {
            String taskId = tasks.get(key);
            output.add(taskNames.get(taskId));          // "build"

            TreeMap<String, String> kids = subtasks.get(taskId);
            if (kids == null) continue;                 // no subtasks -> name only ("ship")

            int count = 0;
            for (String kidKey : kids.keySet()) {
                count++;
                if (count == kids.size()) {
                    output.add("\\- " + kids.get(kidKey));   // last child  -> "\- review"
                } else {
                    output.add("|- " + kids.get(kidKey));    // other child -> "|- code"
                }
            }
        }
        return output;
    }

    // ===== Tests (not part of the solution) =====
    static int passed = 0, failed = 0;

    static void check(String name, String[] input, String[] want) {
        List<String> got = solve(Arrays.asList(input));
        if (got.equals(Arrays.asList(want))) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name + "\n   got:  " + got + "\n   want: " + Arrays.asList(want));
        }
    }

    static void runTests() {
        check("official example 1", new String[]{"2026-01-03,subtask,s2,t1,review", "2026-01-02,task,t2,ship",
                "2026-01-01,task,t1,build", "2026-01-02,subtask,s1,t1,code"},
                new String[]{"build", "|- code", "\\- review", "ship"});
        check("official example 2", new String[]{"2026-02-01,task,b,Beta", "2026-02-01,subtask,x2,a,write tests",
                "2026-02-01,task,a,Alpha", "2026-02-01,subtask,x1,a,draft spec", "2026-02-03,subtask,y1,b,deploy"},
                new String[]{"Alpha", "|- draft spec", "\\- write tests", "Beta", "\\- deploy"});
        check("ids compare as text: t10 before t2", new String[]{"2026-01-01,task,t2,Two",
                "2026-01-01,task,t10,Ten", "2026-01-01,subtask,s,t10,only kid"},
                new String[]{"Ten", "\\- only kid", "Two"});
        check("date beats id", new String[]{"2026-05-02,task,a,Later", "2026-05-01,task,z,Earlier"},
                new String[]{"Earlier", "Later"});
        check("subtask before its parent, three children", new String[]{"2026-01-03,subtask,c,p,third",
                "2026-01-01,subtask,a,p,first", "2026-01-02,subtask,b,p,second", "2026-01-01,task,p,Parent"},
                new String[]{"Parent", "|- first", "|- second", "\\- third"});
        check("empty input", new String[]{}, new String[]{});
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
