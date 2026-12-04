import java.util.*;

/*
 * Running example used in every comment below (official example 2):
 *
 *   rows      = "1,Alice,alice@gmail.com,Stripe", "2,Alicia,alice@gmail.com,Stripe",
 *               "3,Bob,bob@yahoo.com,Google",     "5,Alicia,carol@outlook.com,Stripe"
 *   weights   = "name,0.2", "email,0.5", "company,0.3"
 *   threshold = 0.5, targetId = 1
 *   output    = [2, 5]   (1-2 scores 0.8; 2-5 scores 0.2 + 0.3 = 0.5; 5 reaches 1 through 2)
 */
public class RecordLinkageComponent {

    public static int[] findLinkedComponent(String[] rows, String[] weights, float threshold, int targetId) {

        // ---------- Step 1: HashMap to store the weights (same as Part 1) ----------
        // Input:  "name,0.2", "email,0.5", "company,0.3"
        // Output: weightMap {name -> 0.2, email -> 0.5, company -> 0.3}
        HashMap<String, Float> weightMap = new HashMap<>();

        for (int i = 0; i < weights.length; i++) {
            String[] rowFields = weights[i].split(",");
            weightMap.put(rowFields[0], Float.parseFloat(rowFields[1]));
        }

        // ---------- Step 2: HashMap to store id -> "name,email,company" (same as Part 1) ----------
        // Input:  "2,Alicia,alice@gmail.com,Stripe"
        // Output: customerMap {2 -> "Alicia,alice@gmail.com,Stripe"}
        // Why:    this time the target stays in the map too, because BFS starts from it
        HashMap<Integer, String> customerMap = new HashMap<>();
        int[] ids = new int[rows.length];

        for (int i = 0; i < rows.length; i++) {
            String[] currentRowFields = rows[i].split(",", 2);
            int custId = Integer.parseInt(currentRowFields[0]);
            ids[i] = custId;
            customerMap.put(custId, currentRowFields[1]);
        }

        // ---------- Step 3: BFS from the target ----------
        // Input:  start at 1
        // Output: visited {1, 2, 5}
        // Why:    "linked" is transitive, so 5 joins through 2 even though 1-5 only scores 0.3.
        //         Each record taken from the queue is scored against every record not visited yet;
        //         anything at or above the threshold is visited and added to the queue.
        //
        //   take 1: 1-2 = 0.8 yes, 1-3 = 0 no, 1-5 = 0.3 no      queue [2]
        //   take 2: 2-3 = 0 no,    2-5 = 0.2 + 0.3 = 0.5 yes     queue [5]
        //   take 5: 5-3 = 0 no                                    queue []  -> done
        Set<Integer> visited = new HashSet<>();
        Queue<Integer> queue = new LinkedList<>();
        visited.add(targetId);
        queue.add(targetId);

        while (!queue.isEmpty()) {
            int current = queue.poll();

            for (int i = 0; i < ids.length; i++) {
                int other = ids[i];
                if (visited.contains(other)) {
                    continue;
                }
                float score = similarity(customerMap.get(current), customerMap.get(other), weightMap);
                if (score >= threshold) {                // ">=": exactly on the threshold counts
                    visited.add(other);
                    queue.add(other);
                }
            }
        }

        // ---------- Step 4: everyone visited except the target, sorted ----------
        // Input:  visited {1, 2, 5}   Output: [2, 5]
        int[] result = new int[visited.size() - 1];
        int count = 0;
        for (int id : visited) {
            if (id != targetId) {
                result[count] = id;
                count++;
            }
        }
        Arrays.sort(result);

        return result;
    }

    // Input:  "Alicia,alice@gmail.com,Stripe" and "Alicia,carol@outlook.com,Stripe"
    // Output: 0.2 (name) + 0.3 (company) = 0.5
    // Why:    Part 1's field-by-field scoring, moved into a helper because BFS calls it many times
    private static float similarity(String first, String second, HashMap<String, Float> weightMap) {
        String[] a = first.split(",");
        String[] b = second.split(",");
        float score = 0;

        if (a[0].equals(b[0])) {
            score += weightMap.get("name");
        }
        if (a[1].equals(b[1])) {
            score += weightMap.get("email");
        }
        if (a[2].equals(b[2])) {
            score += weightMap.get("company");
        }
        return score;
    }

    // ===== Tests (not part of the solution) =====
    static int passed = 0, failed = 0;

    static void check(String name, int[] got, int[] want) {
        if (Arrays.equals(got, want)) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name + "\n   got:  " + Arrays.toString(got) + "\n   want: " + Arrays.toString(want));
        }
    }

    public static void main(String[] args) {
        String[] w = {"name,0.2", "email,0.5", "company,0.3"};
        check("official 1", findLinkedComponent(new String[]{"1,Alice,alice@gmail.com,Stripe", "2,Alicia,alice@gmail.com,Stripe",
                "3,Alice,alice@yahoo.com,Google", "4,Bob,bob@gmail.com,Stripe"}, w, 0.5f, 1), new int[]{2});
        check("official 2", findLinkedComponent(new String[]{"1,Alice,alice@gmail.com,Stripe", "2,Alicia,alice@gmail.com,Stripe",
                "3,Bob,bob@yahoo.com,Google", "5,Alicia,carol@outlook.com,Stripe"}, w, 0.5f, 1), new int[]{2, 5});

        // Extra edge cases
        check("target linked to nobody", findLinkedComponent(new String[]{"1,A,a,X", "2,B,b,Y"}, w, 0.5f, 1), new int[]{});
        check("chain of 4 (1-2-3-4, each only to the next)", findLinkedComponent(new String[]{
                "1,A,e1,X", "2,A,e2,Y", "3,B,e2,Z", "4,B,e3,W"},
                new String[]{"name,0.5", "email,0.5", "company,0.0"}, 0.5f, 1), new int[]{2, 3, 4});
        check("target in the middle of the chain", findLinkedComponent(new String[]{
                "1,A,e1,X", "2,A,e2,Y", "3,B,e2,Z", "4,B,e3,W"},
                new String[]{"name,0.5", "email,0.5", "company,0.0"}, 0.5f, 3), new int[]{1, 2, 4});
        check("two separate groups", findLinkedComponent(new String[]{"1,A,a,X", "2,A,b,Y", "3,C,c,Z", "4,C,d,W"},
                new String[]{"name,0.6", "email,0.2", "company,0.2"}, 0.5f, 4), new int[]{3});
        check("ids sorted, not input order", findLinkedComponent(new String[]{"9,A,a,X", "1,A,a,X", "4,A,a,X"}, w, 1.0f, 1), new int[]{4, 9});
        check("threshold 0 links everyone", findLinkedComponent(new String[]{"3,A,a,X", "1,B,b,Y", "2,C,c,Z"}, w, 0.0f, 1), new int[]{2, 3});
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
