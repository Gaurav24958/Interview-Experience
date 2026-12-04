import java.util.*;

/*
 * Running example used in every comment below (official example 1):
 *
 *   events = "1,ADD_GIFTCARD,cust1,gc1,5000,10"
 *            "2,ADD_GIFTCARD,cust1,gc2,4000,5"
 *            "3,CHARGE,chg1,cust1,6000,10000"
 *            "11,CHARGE,chg2,cust1,1000,10000"
 *   output = "", "", "0,gc1:2000,gc2:4000", "1000"
 *
 *   chg1: gc2 expires first (5), so it is drained first (4000), then 2000 from gc1.
 *         The output lists the cards in id order: gc1 before gc2.
 *   chg2 at time 11: gc1 expired at 10, so the credit card pays all 1000.
 */
public class SplitTenderPart2 {

    public static String[] processEvents(String[] events) {

        // CUSTOMER_ID -> ( VALID_BEFORE -> ( CARD_ID -> BALANCE ) )
        // e.g. cust1 -> {10 -> {gc1 -> 5000}}
        // Both inner maps are TreeMaps, so walking them gives the spending order:
        // earliest expiry first, and for the same expiry the smaller card id first.
        Map<String, TreeMap<Long, TreeMap<String, Long>>> customerCards = new HashMap<>();

        String[] result = new String[events.length];
        Arrays.fill(result, "");

        for (int i = 0; i < events.length; i++) {

            String[] transaction = events[i].split(",");
            long time = Long.parseLong(transaction[0]);

            if (transaction[1].equals("ADD_GIFTCARD")) {

                // Input:  "2,ADD_GIFTCARD,cust1,gc2,4000,5"
                // Output: customerCards {cust1 -> {5 -> {gc2 -> 4000}, 10 -> {gc1 -> 5000}}}
                String customerId = transaction[2];
                String cardId = transaction[3];
                long amount = Long.parseLong(transaction[4]);
                long validBefore = Long.parseLong(transaction[5]);

                addCard(customerCards, customerId, validBefore, cardId, amount);

            } else if (transaction[1].equals("CHARGE")) {

                // Input:  "3,CHARGE,chg1,cust1,6000,10000"
                // Output: "0,gc1:2000,gc2:4000"
                String customerId = transaction[3];
                long chargeAmount = Long.parseLong(transaction[4]);

                long remaining = chargeAmount;

                // CARD_ID -> AMOUNT_USED (TreeMap: the output lists cards in card id order)
                TreeMap<String, Long> cardsUsed = new TreeMap<>();

                if (customerCards.containsKey(customerId)) {
                    for (long validBefore : customerCards.get(customerId).keySet()) {

                        // Expired: time >= valid_before. Time only moves forward,
                        // so skipping an expired card is the same as voiding it.
                        if (time >= validBefore) {
                            continue;
                        }

                        TreeMap<String, Long> cards = customerCards.get(customerId).get(validBefore);
                        for (String cardId : cards.keySet()) {
                            long balance = cards.get(cardId);

                            // Calculate gift card deduction: gc2: min(4000, 6000) = 4000, then gc1: min(5000, 2000) = 2000
                            long giftCardUsed = Math.min(balance, remaining);

                            if (giftCardUsed > 0) {
                                // Update gift card balance and what is left to pay
                                cards.put(cardId, balance - giftCardUsed);
                                remaining = remaining - giftCardUsed;
                                cardsUsed.put(cardId, giftCardUsed);
                            }
                        }
                    }
                }

                // Whatever is left goes on the credit card
                long creditCardCharge = remaining;

                // Construct output: "0" + ",gc1:2000" + ",gc2:4000"
                String output = String.valueOf(creditCardCharge);
                for (String cardId : cardsUsed.keySet()) {
                    output = output + "," + cardId + ":" + cardsUsed.get(cardId);
                }
                result[i] = output;
            }
        }

        return result;
    }

    // Input:  cust1, 10, gc1, 5000   Output: customerCards {cust1 -> {10 -> {gc1 -> 5000}}}
    private static void addCard(Map<String, TreeMap<Long, TreeMap<String, Long>>> customerCards,
                                String customerId, long validBefore, String cardId, long amount) {
        if (!customerCards.containsKey(customerId)) {
            customerCards.put(customerId, new TreeMap<>());
        }
        if (!customerCards.get(customerId).containsKey(validBefore)) {
            customerCards.get(customerId).put(validBefore, new TreeMap<>());
        }
        customerCards.get(customerId).get(validBefore).put(cardId, amount);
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
        check("official 1", processEvents(new String[]{"1,ADD_GIFTCARD,cust1,gc1,5000,10", "2,ADD_GIFTCARD,cust1,gc2,4000,5",
                "3,CHARGE,chg1,cust1,6000,10000", "11,CHARGE,chg2,cust1,1000,10000"}),
                new String[]{"", "", "0,gc1:2000,gc2:4000", "1000"});
        check("official 2", processEvents(new String[]{"1,ADD_GIFTCARD,alice,z,400,5", "2,ADD_GIFTCARD,alice,a,500,10",
                "3,CHARGE,c1,alice,600,10000", "5,CHARGE,c2,alice,400,10000"}), new String[]{"", "", "0,a:200,z:400", "100,a:300"});

        // Extra edge cases
        check("expires exactly at valid_before", processEvents(new String[]{"1,ADD_GIFTCARD,a,g,500,5", "5,CHARGE,c,a,100,10000"}),
                new String[]{"", "100"});
        check("same expiry -> smaller id first", processEvents(new String[]{"1,ADD_GIFTCARD,a,b2,100,9", "1,ADD_GIFTCARD,a,b1,100,9",
                "2,CHARGE,c,a,150,10000"}), new String[]{"", "", "0,b1:100,b2:50"});
        check("three cards, only the needed ones used", processEvents(new String[]{"1,ADD_GIFTCARD,a,x,100,3",
                "1,ADD_GIFTCARD,a,y,100,4", "1,ADD_GIFTCARD,a,w,100,5", "2,CHARGE,c,a,150,10000"}),
                new String[]{"", "", "", "0,x:100,y:50"});
        check("no cards", processEvents(new String[]{"1,CHARGE,c,a,70,10000"}), new String[]{"70"});
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
