import java.util.*;

/*
 * Running example used in every comment below (official example 1):
 *
 *   rows      = "1,Alice,alice@gmail.com,Stripe", "2,Alicia,alice@gmail.com,Stripe",
 *               "3,Alice,alice@yahoo.com,Google", "4,Bob,bob@gmail.com,Stripe"
 *   weights   = "name,0.2", "email,0.5", "company,0.3"
 *   threshold = 0.5, targetId = 1
 *   output    = [2]      (record 2 scores 0.5 + 0.3 = 0.8; 3 scores 0.2; 4 scores 0.3)
 */
public class RecordLinkageDirect {

    public static int[] findLinkedRecords(String[] rows, String[] weights, float threshold, int targetId) {

        // ---------- Step 1: HashMap to store the weights ----------
        // Input:  "name,0.2", "email,0.5", "company,0.3"
        // Output: weightMap {name -> 0.2, email -> 0.5, company -> 0.3}
        // Why:    later I can ask weightMap.get("email") without caring about the order of the list
        HashMap<String, Float> weightMap = new HashMap<>();

        for (int i = 0; i < weights.length; i++) {
            String curow = weights[i];
            String[] rowFields = curow.split(",");

            weightMap.put(rowFields[0], Float.parseFloat(rowFields[1]));
        }

        // ---------- Step 2: HashMap to store id -> "name,email,company" ----------
        // Input:  "2,Alicia,alice@gmail.com,Stripe"
        // Output: customerMap {2 -> "Alicia,alice@gmail.com,Stripe"}, ids [2, ...]
        // Why:    split(",", 2) cuts only at the FIRST comma: [id, everything else].
        //         The target's own details go into name / email / company instead.
        HashMap<Integer, String> customerMap = new HashMap<>();

        String name = "";
        String email = "";
        String company = "";

        int[] ids = new int[rows.length];
        int a = 0;                                  // how many non-target ids are stored

        for (int i = 0; i < rows.length; i++) {
            String currentRow = rows[i];
            String[] currentRowFields = currentRow.split(",", 2);

            int custId = Integer.parseInt(currentRowFields[0]);
            String custDetails = currentRowFields[1];

            // Retrieve target ID details first
            // Input:  "1,Alice,alice@gmail.com,Stripe"   Output: name Alice, email alice@gmail.com, company Stripe
            if (custId == targetId) {
                String[] targetIdDetails = custDetails.split(",");
                name = targetIdDetails[0];
                email = targetIdDetails[1];
                company = targetIdDetails[2];
                continue;                           // the target is never compared with itself
            }

            // Store only the other ids
            ids[a] = custId;
            customerMap.put(custId, custDetails);
            a++;
        }

        // ---------- Step 3: match the target's details with every other customer ----------
        // Input:  record 2 = Alicia, alice@gmail.com, Stripe
        // Output: name no (0) + email yes (0.5) + company yes (0.3) = 0.8 >= 0.5 -> linked
        // Why:    each matching field adds its weight; linked when the total reaches the threshold
        int[] temp = new int[rows.length];
        int count = 0;

        for (int i = 0; i < a; i++) {

            String toCompare = customerMap.get(ids[i]);
            String[] toCompareDetails = toCompare.split(",");

            String nameToCompare = toCompareDetails[0];
            String emailToCompare = toCompareDetails[1];
            String companyToCompare = toCompareDetails[2];

            float score = 0;

            if (name.equals(nameToCompare)) {
                score += weightMap.get("name");
            }

            if (email.equals(emailToCompare)) {
                score += weightMap.get("email");
            }

            if (company.equals(companyToCompare)) {
                score += weightMap.get("company");
            }

            if (score >= threshold) {               // ">=": exactly on the threshold counts
                temp[count] = ids[i];
                count++;
            }
        }

        // ---------- Step 4: copy only the matching ids, then sort ----------
        // Input:  temp [2, 0, 0, 0], count 1   Output: result [2]
        // Why:    temp was made big enough for everyone; the answer has exactly count ids
        int[] result = new int[count];

        for (int i = 0; i < count; i++) {
            result[i] = temp[i];
        }

        // Sort result in ascending order
        Arrays.sort(result);

        return result;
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
        String[] rows = {"1,Alice,alice@gmail.com,Stripe", "2,Alicia,alice@gmail.com,Stripe", "3,Alice,alice@yahoo.com,Google",
                "4,Bob,bob@gmail.com,Stripe"};
        String[] w = {"name,0.2", "email,0.5", "company,0.3"};
        check("official 1", findLinkedRecords(rows, w, 0.5f, 1), new int[]{2});
        check("official 2", findLinkedRecords(rows, w, 0.5f, 4), new int[]{});

        // Extra edge cases
        check("exactly at threshold counts (0.2 + 0.3)", findLinkedRecords(new String[]{"1,A,x,S", "2,A,y,S"}, w, 0.5f, 1), new int[]{2});
        check("decimals: 0.1 + 0.2 vs 0.3", findLinkedRecords(new String[]{"1,A,x,S", "2,A,x,T"},
                new String[]{"name,0.1", "email,0.2", "company,0.7"}, 0.3f, 1), new int[]{2});
        check("ids returned sorted", findLinkedRecords(new String[]{"9,A,x,S", "5,A,x,S", "1,A,x,S"}, w, 1.0f, 1), new int[]{5, 9});
        check("threshold 0 links everyone", findLinkedRecords(rows, w, 0.0f, 1), new int[]{2, 3, 4});
        check("target not first in the list", findLinkedRecords(new String[]{"2,A,x,S", "1,A,x,S"}, w, 1.0f, 1), new int[]{2});
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
