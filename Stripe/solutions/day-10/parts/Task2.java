import java.util.*;

public class Task2 {

    // How to run:  java Task2.java < input.txt     (or type the lines, then press Ctrl+D)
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
        for (String out : task2PrintWithMarkers(lines.toArray(new String[0]))) {
            System.out.println(out);
        }
    }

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
}
