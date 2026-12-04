import java.util.*;

/*
 * Running example used in every comment below (official example 5):
 *
 *   events = evt_1,0,payment,payment_1,create,merchant_1,-
 *            evt_2,1,payment,payment_1,authorize,-,10
 *            evt_3,2,merchant_update,-,-,merchant_1,85        <- merchant_1 is now BLOCKED
 *            evt_4,3,payment,payment_2,create,merchant_1,-
 *            evt_5,4,payment,payment_2,authorize,-,20         <- ignored: merchant blocked
 *            evt_6,5,payment,payment_1,capture,-,10
 *            evt_7,6,merchant_update,-,-,merchant_1,10        <- stays blocked
 *   output = ["payment_1,merchant_1,successful,10,10,5",
 *             "payment_2,merchant_1,created,0,0,3"]
 */
public class AsyncEventProcessing {

    public static String[] processEvents(String[] events) {
        // payment_id -> its current picture as a String[]:
        //   [0] merchant   [1] state   [2] authorized   [3] captured   [4] last_event_at
        //   e.g. payment_1 -> [merchant_1, successful, 10, 10, 5]
        // Why LinkedHashMap: the output must list payments in the order they were CREATED,
        //      and a LinkedHashMap remembers the order its keys were first added.
        LinkedHashMap<String, String[]> payments = new LinkedHashMap<>();
        // Why a HashSet: "is this event_id one we've already seen?" in one step.
        HashSet<String> seenEventIds = new HashSet<>();
        HashSet<String> blockedMerchants = new HashSet<>();

        for (String event : events) {
            // ---------- Step 1: split the event into its 7 columns ----------
            // Input : "evt_2,1,payment,payment_1,authorize,-,10"
            // Output: id=evt_2  time=1  type=payment  payment=payment_1  kind=authorize  merchant=-  amount=10
            String[] f = event.split(",", -1);
            String eventId = f[0];
            long time = Long.parseLong(f[1]);
            String eventType = f[2];
            String paymentId = f[3];
            String paymentEventType = f[4];
            String merchantId = f[5];
            String amountText = f[6];

            // ---------- Step 2: never process the same event_id twice ----------
            // Why: events can be delivered twice. We remember every id the first time we see it.
            if (seenEventIds.contains(eventId)) {
                continue;
            }
            seenEventIds.add(eventId);

            // ---------- Step 3: merchant risk updates ----------
            // evt_3 (risk 85) -> merchant_1 blocked.   evt_7 (risk 10) -> still blocked.
            // Why only add: once blocked, a merchant stays blocked, so a low score changes nothing.
            if (eventType.equals("merchant_update")) {
                int risk = Integer.parseInt(amountText);
                if (risk >= 80) {
                    blockedMerchants.add(merchantId);
                }
                continue;                                   // doesn't touch any payment
            }

            String[] p = payments.get(paymentId);           // null if it was never created

            // ---------- Step 4: refunds (only from successful) ----------
            if (eventType.equals("refund")) {
                if (p != null && p[1].equals("successful")) {
                    p[1] = "refunded";
                    p[4] = String.valueOf(time);            // only state and time change
                }
                continue;
            }

            // ---------- Step 5: payment events, following the state table ----------
            // Why check the state first: an event that isn't allowed in the current state is
            //      simply ignored, and an ignored event changes nothing (not even lastEventAt).
            if (paymentEventType.equals("create")) {
                // evt_1 -> payment_1 created at 0     evt_4 -> payment_2 created at 3
                if (p == null) {
                    payments.put(paymentId, new String[]{merchantId, "created", "0", "0", String.valueOf(time)});
                }

            } else if (paymentEventType.equals("authorize")) {
                // evt_2 -> payment_1 authorized 10.   evt_5 -> ignored (merchant_1 is blocked)
                boolean stateAllows = p != null && (p[1].equals("created") || p[1].equals("authorized"));
                if (stateAllows && !blockedMerchants.contains(p[0])) {
                    long authorized = Long.parseLong(p[2]) + Long.parseLong(amountText);
                    p[2] = String.valueOf(authorized);
                    p[1] = "authorized";
                    p[4] = String.valueOf(time);
                }

            } else if (paymentEventType.equals("capture")) {
                // evt_6 -> payment_1 captured 10 of 10 -> successful at 5
                // (capture is still allowed for a blocked merchant)
                boolean stateAllows = p != null && (p[1].equals("authorized") || p[1].equals("partially_captured"));
                if (stateAllows) {
                    long captured = Long.parseLong(p[3]) + Long.parseLong(amountText);
                    p[3] = String.valueOf(captured);
                    if (captured == Long.parseLong(p[2])) {
                        p[1] = "successful";
                    } else {
                        p[1] = "partially_captured";
                    }
                    p[4] = String.valueOf(time);
                }
            }
        }

        // ---------- Step 6: one line per payment, in creation order ----------
        // payment_1 -> "payment_1,merchant_1,successful,10,10,5"
        List<String> output = new ArrayList<>();
        for (String paymentId : payments.keySet()) {
            String[] p = payments.get(paymentId);
            output.add(paymentId + "," + p[0] + "," + p[1] + "," + p[2] + "," + p[3] + "," + p[4]);
        }
        return output.toArray(new String[0]);
    }

    // ===== Tests (not part of the solution) =====
    static int passed = 0, failed = 0;
    static void check(String name, String[] got, String[] want) {
        if (Arrays.equals(got, want)) { passed++; System.out.println("[PASS] " + name); }
        else { failed++; System.out.println("[FAIL] " + name + "\n   got:  " + Arrays.toString(got) + "\n   want: " + Arrays.toString(want)); }
    }

    public static void main(String[] args) {
        check("ex1", processEvents(new String[]{"evt_1,0,payment,payment_1,create,merchant_1,-","evt_2,1,payment,payment_2,create,merchant_2,-","evt_3,2,payment,payment_1,authorize,-,10","evt_4,3,payment,payment_2,authorize,-,25","evt_5,4,payment,payment_1,capture,-,10","evt_6,5,payment,payment_2,capture,-,5"}),
                new String[]{"payment_1,merchant_1,successful,10,10,4","payment_2,merchant_2,partially_captured,25,5,5"});
        check("ex2 (duplicate event id)", processEvents(new String[]{"evt_1,0,payment,payment_1,create,merchant_1,-","evt_2,1,payment,payment_2,create,merchant_2,-","evt_3,2,payment,payment_1,authorize,-,10","evt_4,3,payment,payment_1,authorize,-,10","evt_5,4,payment,payment_2,authorize,-,15","evt_6,5,payment,payment_1,capture,-,10","evt_6,5,payment,payment_1,capture,-,10","evt_7,6,payment,payment_2,capture,-,15"}),
                new String[]{"payment_1,merchant_1,partially_captured,20,10,5","payment_2,merchant_2,successful,15,15,6"});
        check("ex3 (out of order)", processEvents(new String[]{"evt_1,0,payment,payment_1,create,merchant_1,-","evt_2,1,payment,payment_2,capture,-,20","evt_3,2,payment,payment_1,capture,-,10","evt_4,3,payment,payment_2,create,merchant_2,-","evt_5,4,payment,payment_1,authorize,-,10","evt_6,5,payment,payment_2,authorize,-,20","evt_7,6,payment,payment_1,capture,-,10","evt_8,7,payment,payment_1,authorize,-,5","evt_9,8,payment,payment_2,capture,-,10","evt_10,9,payment,payment_2,capture,-,10"}),
                new String[]{"payment_1,merchant_1,successful,10,10,6","payment_2,merchant_2,successful,20,20,9"});
        check("ex4 (refunds)", processEvents(new String[]{"evt_1,0,payment,payment_1,create,merchant_1,-","evt_2,1,payment,payment_2,create,merchant_2,-","evt_3,2,payment,payment_1,authorize,-,10","evt_4,3,payment,payment_2,authorize,-,20","evt_5,4,payment,payment_1,capture,-,10","evt_6,5,payment,payment_2,capture,-,20","evt_7,6,refund,payment_1,-,-,-","evt_8,7,refund,payment_2,-,-,-","evt_9,8,refund,payment_1,-,-,-"}),
                new String[]{"payment_1,merchant_1,refunded,10,10,6","payment_2,merchant_2,refunded,20,20,7"});
        check("ex5 (blocked merchant)", processEvents(new String[]{"evt_1,0,payment,payment_1,create,merchant_1,-","evt_2,1,payment,payment_1,authorize,-,10","evt_3,2,merchant_update,-,-,merchant_1,85","evt_4,3,payment,payment_2,create,merchant_1,-","evt_5,4,payment,payment_2,authorize,-,20","evt_6,5,payment,payment_1,capture,-,10","evt_7,6,merchant_update,-,-,merchant_1,10"}),
                new String[]{"payment_1,merchant_1,successful,10,10,5","payment_2,merchant_1,created,0,0,3"});
        // extra
        check("just created -> zeros", processEvents(new String[]{"e1,7,payment,p,create,m,-"}), new String[]{"p,m,created,0,0,7"});
        check("second create for same payment ignored", processEvents(new String[]{"e1,1,payment,p,create,m,-","e2,2,payment,p,create,other,-"}), new String[]{"p,m,created,0,0,1"});
        check("refund before success ignored", processEvents(new String[]{"e1,1,payment,p,create,m,-","e2,2,payment,p,authorize,-,5","e3,3,refund,p,-,-,-"}), new String[]{"p,m,authorized,5,0,2"});
        check("risk exactly 80 blocks, 79 doesn't", processEvents(new String[]{"e1,1,merchant_update,-,-,a,79","e2,2,merchant_update,-,-,b,80","e3,3,payment,pa,create,a,-","e4,4,payment,pb,create,b,-","e5,5,payment,pa,authorize,-,5","e6,6,payment,pb,authorize,-,5"}),
                new String[]{"pa,a,authorized,5,0,5","pb,b,created,0,0,4"});
        check("blocked: partially captured payment can still finish", processEvents(new String[]{"e1,1,payment,p,create,m,-","e2,2,payment,p,authorize,-,10","e3,3,payment,p,capture,-,4","e4,4,merchant_update,-,-,m,99","e5,5,payment,p,capture,-,6","e6,6,refund,p,-,-,-"}),
                new String[]{"p,m,refunded,10,10,6"});
        check("events for an unknown payment are ignored", processEvents(new String[]{"e1,1,payment,ghost,authorize,-,5","e2,2,refund,ghost,-,-,-"}), new String[]{});
        check("no events", processEvents(new String[]{}), new String[]{});
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
