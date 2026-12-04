import java.util.*;

/*
 * Running example used in every comment below (official example 1):
 *
 *   lines = "2026-01-03,subtask,s2,t1,review"
 *           "2026-01-02,task,t2,ship"
 *           "2026-01-01,task,t1,build"
 *           "2026-01-02,subtask,s1,t1,code"
 */
public class TaskHierarchyParts {

    // ================= TASK 1: build the hierarchy =================
    // Goal:   group every subtask under its parent, sorted. Nothing is printed with markers yet,
    //         so this part returns one summary line per task to SHOW the structure is right.
    // Output: "build -> code, review", "ship -> (no subtasks)"
    public static String[] task1BuildHierarchy(String[] lines) {
        // tasks:     "date,taskId" -> taskId     (TreeMap = sorted by date, then id)
        // taskNames: taskId -> name
        // subtasks:  parentId -> ("date,subId" -> name)   (inner TreeMap = children sorted)
        TreeMap<String, String> tasks = new TreeMap<>();
        HashMap<String, String> taskNames = new HashMap<>();
        HashMap<String, TreeMap<String, String>> subtasks = new HashMap<>();

        for (String line : lines) {
            String[] f = line.split(",");
            String date = f[0];
            String id = f[2];
            if (f[1].equals("task")) {
                // Input:  "2026-01-01,task,t1,build"
                // Output: tasks {"2026-01-01,t1" -> t1}, taskNames {t1 -> build}
                // Why:    dates are 10 chars, so "date,id" sorts by date first, then id
                tasks.put(date + "," + id, id);
                taskNames.put(id, f[3]);
            } else {
                // Input:  "2026-01-03,subtask,s2,t1,review"
                // Output: subtasks {t1 -> {"2026-01-03,s2" -> review}}
                // Why:    group under the parent id; the parent may not have been read yet
                String parentId = f[3];
                if (!subtasks.containsKey(parentId)) {
                    subtasks.put(parentId, new TreeMap<>());
                }
                subtasks.get(parentId).put(date + "," + id, f[4]);
            }
        }

        // Show the structure: "taskName -> child, child"
        List<String> output = new ArrayList<>();
        for (String key : tasks.keySet()) {
            String taskId = tasks.get(key);
            TreeMap<String, String> kids = subtasks.get(taskId);
            if (kids == null) {
                output.add(taskNames.get(taskId) + " -> (no subtasks)");     // "ship -> (no subtasks)"
                continue;
            }
            String children = "";
            for (String kidKey : kids.keySet()) {
                if (!children.isEmpty()) {
                    children = children + ", ";
                }
                children = children + kids.get(kidKey);
            }
            output.add(taskNames.get(taskId) + " -> " + children);           // "build -> code, review"
        }
        return output.toArray(new String[0]);
    }

    // ================= TASK 2: print every child with "|- " =================
    // Same reading code as Task 1. ONLY the printing loop changes:
    // the task name on its own line, then each child on its own line with "|- " in front.
    // Output: "build", "|- code", "|- review", "ship"
    public static String[] task2PrintWithMarkers(String[] lines) {
        TreeMap<String, String> tasks = new TreeMap<>();
        HashMap<String, String> taskNames = new HashMap<>();
        HashMap<String, TreeMap<String, String>> subtasks = new HashMap<>();

        for (String line : lines) {                      // (unchanged from Task 1)
            String[] f = line.split(",");
            String date = f[0];
            String id = f[2];
            if (f[1].equals("task")) {
                tasks.put(date + "," + id, id);
                taskNames.put(id, f[3]);
            } else {
                String parentId = f[3];
                if (!subtasks.containsKey(parentId)) {
                    subtasks.put(parentId, new TreeMap<>());
                }
                subtasks.get(parentId).put(date + "," + id, f[4]);
            }
        }

        List<String> output = new ArrayList<>();
        for (String key : tasks.keySet()) {
            String taskId = tasks.get(key);
            output.add(taskNames.get(taskId));           // NEW: "build" on its own line
            TreeMap<String, String> kids = subtasks.get(taskId);
            if (kids == null) {
                continue;                                // "ship": name only
            }
            for (String kidKey : kids.keySet()) {
                output.add("|- " + kids.get(kidKey));    // NEW: "|- code", "|- review"
            }
        }
        return output.toArray(new String[0]);
    }

    // ================= TASK 2b: the LAST child gets "\- " =================
    // Same as Task 2. ONLY the inner loop changes: count the children, and when
    // count == size it's the last one, so it gets "\- " instead of "|- ".
    // Output: "build", "|- code", "\- review", "ship"
    public static String[] task2bMarkLastChild(String[] lines) {
        TreeMap<String, String> tasks = new TreeMap<>();
        HashMap<String, String> taskNames = new HashMap<>();
        HashMap<String, TreeMap<String, String>> subtasks = new HashMap<>();

        for (String line : lines) {                      // (unchanged from Task 1)
            String[] f = line.split(",");
            String date = f[0];
            String id = f[2];
            if (f[1].equals("task")) {
                tasks.put(date + "," + id, id);
                taskNames.put(id, f[3]);
            } else {
                String parentId = f[3];
                if (!subtasks.containsKey(parentId)) {
                    subtasks.put(parentId, new TreeMap<>());
                }
                subtasks.get(parentId).put(date + "," + id, f[4]);
            }
        }

        List<String> output = new ArrayList<>();
        for (String key : tasks.keySet()) {
            String taskId = tasks.get(key);
            output.add(taskNames.get(taskId));
            TreeMap<String, String> kids = subtasks.get(taskId);
            if (kids == null) {
                continue;
            }
            int count = 0;                               // NEW: which child am I on?
            for (String kidKey : kids.keySet()) {
                count++;
                if (count == kids.size()) {
                    output.add("\\- " + kids.get(kidKey));   // NEW: last child -> "\- review"
                } else {
                    output.add("|- " + kids.get(kidKey));    // others stay   -> "|- code"
                }
            }
        }
        return output.toArray(new String[0]);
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
        String[] ex1 = {"2026-01-03,subtask,s2,t1,review", "2026-01-02,task,t2,ship",
                "2026-01-01,task,t1,build", "2026-01-02,subtask,s1,t1,code"};
        String[] ex2 = {"2026-02-01,task,b,Beta", "2026-02-01,subtask,x2,a,write tests",
                "2026-02-01,task,a,Alpha", "2026-02-01,subtask,x1,a,draft spec", "2026-02-03,subtask,y1,b,deploy"};
        String[] text = {"2026-01-01,task,t2,Two", "2026-01-01,task,t10,Ten", "2026-01-01,subtask,s,t10,only kid"};

        check("task 1, example 1", task1BuildHierarchy(ex1), new String[]{"build -> code, review", "ship -> (no subtasks)"});
        check("task 1, example 2", task1BuildHierarchy(ex2), new String[]{"Alpha -> draft spec, write tests", "Beta -> deploy"});
        check("task 1, t10 before t2", task1BuildHierarchy(text), new String[]{"Ten -> only kid", "Two -> (no subtasks)"});
        check("task 1, empty", task1BuildHierarchy(new String[]{}), new String[]{});

        check("task 2, example 1", task2PrintWithMarkers(ex1), new String[]{"build", "|- code", "|- review", "ship"});
        check("task 2, example 2", task2PrintWithMarkers(ex2),
                new String[]{"Alpha", "|- draft spec", "|- write tests", "Beta", "|- deploy"});
        check("task 2, t10 before t2", task2PrintWithMarkers(text), new String[]{"Ten", "|- only kid", "Two"});

        check("task 2b, example 1", task2bMarkLastChild(ex1), new String[]{"build", "|- code", "\\- review", "ship"});
        check("task 2b, example 2", task2bMarkLastChild(ex2),
                new String[]{"Alpha", "|- draft spec", "\\- write tests", "Beta", "\\- deploy"});
        check("task 2b, t10 before t2", task2bMarkLastChild(text), new String[]{"Ten", "\\- only kid", "Two"});
        check("task 2b, three children", task2bMarkLastChild(new String[]{"2026-01-03,subtask,c,p,third",
                "2026-01-01,subtask,a,p,first", "2026-01-02,subtask,b,p,second", "2026-01-01,task,p,Parent"}),
                new String[]{"Parent", "|- first", "|- second", "\\- third"});
        check("task 2b equals final solution", task2bMarkLastChild(ex2), TaskHierarchy.printTaskHierarchy(ex2));

        System.out.println(passed + " passed, " + failed + " failed");
    }
}
