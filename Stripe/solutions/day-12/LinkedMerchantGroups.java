import java.util.*;

/*
 * Running example used in every comment below (official example 1):
 *
 *   records = [merchant_id m1, email a@x.com]
 *             [merchant_id m2, email a@x.com, phone 222]
 *             [merchant_id m3, phone 222]
 *             [merchant_id m4, address 4 Main]
 *   output  = [[m1, m2, m3], [m4]]     (m1-m2 share an email, m2-m3 share a phone)
 */
public class LinkedMerchantGroups {

    static final Set<String> IDENTITY = new HashSet<>(List.of("email", "phone", "address"));

    public static List<List<String>> linkedMerchantGroups(String[][] records) {
        // Step 1: read each record: its id, and its identity "key|value" pairs
        // Input:  [merchant_id, m2, email, a@x.com, phone, 222]
        // Output: ids[1] = m2, keysOf[1] = [email|a@x.com, phone|222]
        // Why:    "email|a@x.com" is a composite key: only the SAME field with the SAME value links
        int n = records.length;
        String[] ids = new String[n];
        List<List<String>> keysOf = new ArrayList<>();
        // "key|value" -> every record index that has it
        HashMap<String, List<Integer>> holders = new HashMap<>();
        for (int r = 0; r < n; r++) {
            keysOf.add(new ArrayList<>());
            String[] row = records[r];
            for (int i = 0; i + 1 < row.length; i += 2) {
                String key = row[i];
                String value = row[i + 1];
                if (key.equals("merchant_id")) {
                    ids[r] = value;
                } else if (IDENTITY.contains(key) && !value.isEmpty()) {
                    String k = key + "|" + value;
                    keysOf.get(r).add(k);
                    if (!holders.containsKey(k)) {
                        holders.put(k, new ArrayList<>());
                    }
                    holders.get(k).add(r);
                }
            }
        }

        // Step 2: BFS from every record not yet in a group
        // Input:  start at m1 -> email|a@x.com -> m2 -> phone|222 -> m3
        // Output: group [m1, m2, m3]
        // Why:    "linked through someone else" = connected in a graph -> BFS collects the whole group
        boolean[] seen = new boolean[n];
        // first id of a sorted group -> the group.  Groups never share an id, so their first ids
        // are all different, and sorting by the first id = sorting by the whole list.
        TreeMap<String, List<String>> groups = new TreeMap<>();
        for (int start = 0; start < n; start++) {
            if (seen[start]) {
                continue;
            }
            List<String> group = new ArrayList<>();
            ArrayDeque<Integer> queue = new ArrayDeque<>();
            queue.add(start);
            seen[start] = true;
            while (!queue.isEmpty()) {
                int r = queue.poll();
                group.add(ids[r]);
                for (String k : keysOf.get(r)) {
                    for (int other : holders.get(k)) {
                        if (!seen[other]) {
                            seen[other] = true;
                            queue.add(other);
                        }
                    }
                }
            }
            Collections.sort(group);
            groups.put(group.get(0), group);
        }
        return new ArrayList<>(groups.values());
    }

    // ===== Tests (not part of the solution) =====
    static int passed = 0, failed = 0;

    static void check(String name, Object got, Object want) {
        if (got.equals(want)) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name + "\n   got:  " + got + "\n   want: " + want);
        }
    }

    public static void main(String[] args) {
        check("official 1", linkedMerchantGroups(new String[][]{{"merchant_id", "m1", "email", "a@x.com"},
                {"merchant_id", "m2", "email", "a@x.com", "phone", "222"}, {"merchant_id", "m3", "phone", "222"},
                {"merchant_id", "m4", "address", "4 Main"}}), List.of(List.of("m1", "m2", "m3"), List.of("m4")));
        check("official 2 (extra field doesn't link)", linkedMerchantGroups(new String[][]{{"merchant_id", "b", "note", "same"},
                {"merchant_id", "a", "note", "same"}, {"merchant_id", "c", "email", "c@x.com"}}),
                List.of(List.of("a"), List.of("b"), List.of("c")));

        // Extra edge cases
        check("same value, different field: no link", linkedMerchantGroups(new String[][]{{"merchant_id", "a", "email", "x"},
                {"merchant_id", "b", "phone", "x"}}), List.of(List.of("a"), List.of("b")));
        check("empty value doesn't link", linkedMerchantGroups(new String[][]{{"merchant_id", "a", "email", ""},
                {"merchant_id", "b", "email", ""}}), List.of(List.of("a"), List.of("b")));
        check("long chain, input reversed", linkedMerchantGroups(new String[][]{{"merchant_id", "d", "phone", "3"},
                {"merchant_id", "c", "phone", "3", "address", "2"}, {"merchant_id", "b", "address", "2", "email", "1"},
                {"merchant_id", "a", "email", "1"}}), List.of(List.of("a", "b", "c", "d")));
        check("merchant_id not first in the row", linkedMerchantGroups(new String[][]{{"email", "e", "merchant_id", "z"},
                {"merchant_id", "y", "email", "e"}}), List.of(List.of("y", "z")));
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
