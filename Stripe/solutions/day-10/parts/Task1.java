import java.util.*;

public class Task1 {

    // How to run:  java Task1.java < input.txt     (or type the lines, then press Ctrl+D)
    public static void main(String[] args) {
        // Read every line from standard input until EOF (the interview had no function stub)
        Scanner scanner = new Scanner(System.in);
        List<String> lines = new ArrayList<>();
        while (scanner.hasNextLine()) {          // false once the input ends (EOF)
            String line = scanner.nextLine();    // nextLine, not next: names contain spaces
            if (line.isEmpty()) {
                continue;                        // skip a stray blank line
            }
            lines.add(line);
        }
        // Solve, then print one result per line
        for (String out : task1BuildHierarchy(lines.toArray(new String[0]))) {
            System.out.println(out);
        }
    }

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
}
