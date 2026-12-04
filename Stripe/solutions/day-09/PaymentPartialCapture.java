import java.util.*;

/*
 * Running example used in every comment below (official example 1):
 *
 *   commands = [CREATE p1 alice bob 100], [APPROVE p1 80], [CAPTURE p1 30], [CAPTURE p1 50], [CANCEL p1]
 *   output   = ["CREATED", "APPROVED", "PARTIALLY_CAPTURED", "SUCCEEDED", "ERROR"]
 */
public class PaymentPartialCapture {

    public static String[] processPayments(String[][] commands) {
        // Two maps keyed by payment id. Why: every command names a payment by id.
        //   states:  id -> "CREATED" / "APPROVED" / "PARTIALLY_CAPTURED" / "SUCCEEDED" / "CANCELLED"
        //   amounts: id -> long[] {created amount, approved amount, captured so far}
        //            e.g. p1 -> [100, 80, 30] after [CAPTURE p1 30]
        // A cancelled or finished payment STAYS in the maps, so its id can't be reused.
        HashMap<String, String> states = new HashMap<>();
        HashMap<String, long[]> amounts = new HashMap<>();
        List<String> output = new ArrayList<>();

        for (String[] c : commands) {
            String type = c[0];
            String id = c[1];
            String state = states.get(id);                   // null if the id was never used
            long[] money = amounts.get(id);
            boolean valid = false;

            // Why "check, then change": every rule is checked before anything is updated,
            //      so an ERROR leaves every payment exactly as it was.
            if (type.equals("CREATE")) {
                // [CREATE p1 alice bob 100] -> CREATED, amounts p1 -> [100, 0, 0]
                long amount = Long.parseLong(c[4]);
                if (state == null && !c[2].isEmpty() && !c[3].isEmpty() && amount > 0) {
                    states.put(id, "CREATED");
                    amounts.put(id, new long[]{amount, 0, 0});
                    valid = true;
                }

            } else if (type.equals("APPROVE")) {
                // [APPROVE p1 80] -> APPROVED, amounts p1 -> [100, 80, 0]  (80 is positive and not more than 100)
                long amount = Long.parseLong(c[4]);
                if (state != null && state.equals("CREATED") && amount > 0 && amount <= money[0]) {
                    money[1] = amount;
                    states.put(id, "APPROVED");
                    valid = true;
                }

            } else if (type.equals("CAPTURE")) {
                // [CAPTURE p1 30] -> 30 of 80   -> PARTIALLY_CAPTURED
                // [CAPTURE p1 50] -> 80 of 80   -> SUCCEEDED
                long amount = Long.parseLong(c[4]);
                boolean stateAllows = state != null && (state.equals("APPROVED") || state.equals("PARTIALLY_CAPTURED"));
                if (stateAllows && amount > 0 && money[2] + amount <= money[1]) {
                    money[2] = money[2] + amount;
                    if (money[2] == money[1]) {
                        states.put(id, "SUCCEEDED");
                    } else {
                        states.put(id, "PARTIALLY_CAPTURED");
                    }
                    valid = true;
                }

            } else if (type.equals("CANCEL")) {
                // [CANCEL p1] after SUCCEEDED -> ERROR (only a CREATED payment can be cancelled)
                if (state != null && state.equals("CREATED")) {
                    states.put(id, "CANCELLED");
                    valid = true;
                }
            }

            if (valid) {
                output.add(states.get(id));
            } else {
                output.add("ERROR");
            }
        }
        return output.toArray(new String[0]);
    }

    // ===== Tests (not part of the solution) =====
    static int passed = 0, failed = 0;
    static void check(String name, String[] got, String[] want) {
        if (Arrays.equals(got, want)) { passed++; System.out.println("[PASS] " + name); }
        else { failed++; System.out.println("[FAIL] " + name + "\n   got:  " + Arrays.toString(got) + "\n   want: " + Arrays.toString(want)); }
    }
    static String[] c(String... f) { return f; }

    public static void main(String[] args) {
        check("ex1", processPayments(new String[][]{c("CREATE","p1","alice","bob","100"),c("APPROVE","p1","","","80"),c("CAPTURE","p1","","","30"),c("CAPTURE","p1","","","50"),c("CANCEL","p1","","","")}),
                new String[]{"CREATED","APPROVED","PARTIALLY_CAPTURED","SUCCEEDED","ERROR"});
        check("ex2", processPayments(new String[][]{c("CREATE","p1","a","b","10"),c("CAPTURE","p1","","","3"),c("APPROVE","p1","","","11"),c("CANCEL","p1","","",""),c("CREATE","p1","a","b","5")}),
                new String[]{"CREATED","ERROR","ERROR","CANCELLED","ERROR"});
        check("ex3 (empty)", processPayments(new String[][]{}), new String[]{});
        // extra
        check("create: empty payer, zero/negative amount", processPayments(new String[][]{c("CREATE","a","","b","5"),c("CREATE","b","x","y","0"),c("CREATE","c","x","y","-3")}), new String[]{"ERROR","ERROR","ERROR"});
        check("approve twice -> ERROR", processPayments(new String[][]{c("CREATE","p","a","b","10"),c("APPROVE","p","","","10"),c("APPROVE","p","","","5")}), new String[]{"CREATED","APPROVED","ERROR"});
        check("over-capture -> ERROR and nothing changes", processPayments(new String[][]{c("CREATE","p","a","b","10"),c("APPROVE","p","","","10"),c("CAPTURE","p","","","7"),c("CAPTURE","p","","","4"),c("CAPTURE","p","","","3")}),
                new String[]{"CREATED","APPROVED","PARTIALLY_CAPTURED","ERROR","SUCCEEDED"});
        check("unknown id", processPayments(new String[][]{c("APPROVE","x","","","1"),c("CANCEL","x","","","")}), new String[]{"ERROR","ERROR"});
        check("capture zero -> ERROR", processPayments(new String[][]{c("CREATE","p","a","b","10"),c("APPROVE","p","","","5"),c("CAPTURE","p","","","0")}), new String[]{"CREATED","APPROVED","ERROR"});
        check("cancel only acts on its own id", processPayments(new String[][]{c("CREATE","p","a","b","10"),c("CREATE","q","a","b","10"),c("CANCEL","p","","",""),c("APPROVE","q","","","10")}),
                new String[]{"CREATED","CREATED","CANCELLED","APPROVED"});
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
