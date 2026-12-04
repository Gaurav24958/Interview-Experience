import java.util.*;

/*
 * Running example used in every comment below (official example 1):
 *
 *   events = "1,ADD_GIFTCARD,cust1,gc1,5000,10"
 *            "2,ADD_GIFTCARD,cust2,gc2,2000,15"
 *            "3,CHARGE,chg1,cust2,3000,10000"
 *            "4,CHARGE,chg2,cust1,3000,10000"
 *   output = "", "", "1000,gc2:2000", "0,gc1:3000"
 */
public class SplitTenderPart1 {

    public static String[] processEvents(String[] events) {

        // CUSTOMER_ID -> CARD_ID | BALANCE
        // e.g. cust2 -> "gc2|2000"
        Map<String, String> customerDetail = new HashMap<>();

        // One answer per event; ADD_GIFTCARD always answers ""
        String[] result = new String[events.length];
        Arrays.fill(result, "");

        for (int i = 0; i < events.length; i++) {

            String[] transaction = events[i].split(",");

            if (transaction[1].equals("ADD_GIFTCARD")) {

                // Input:  "2,ADD_GIFTCARD,cust2,gc2,2000,15"
                // Output: customerDetail {cust2 -> "gc2|2000"}
                String customerId = transaction[2];
                String cardId = transaction[3];
                long amount = Long.parseLong(transaction[4]);

                // Zero-value additions don't replace an existing card
                if (amount > 0) {
                    customerDetail.put(
                        customerId,
                        cardId + "|" + amount
                    );
                }

            } else if (transaction[1].equals("CHARGE")) {

                // Input:  "3,CHARGE,chg1,cust2,3000,10000"   (cust2 -> "gc2|2000")
                // Output: gc2 pays 2000, credit card 1000 -> "1000,gc2:2000"
                String customerId = transaction[3];
                long chargeAmount = Long.parseLong(transaction[4]);

                long giftCardUsed = 0;
                long creditCardCharge = chargeAmount;

                String cardId = "";

                if (customerDetail.containsKey(customerId)) {

                    // Extract card details: "gc2|2000" -> ["gc2", "2000"]
                    // ("\\|" because | means OR in a regex)
                    String[] details =
                        customerDetail.get(customerId).split("\\|");

                    cardId = details[0];
                    long balance = Long.parseLong(details[1]);

                    // Calculate gift card deduction: min(2000, 3000) = 2000
                    giftCardUsed = Math.min(balance, chargeAmount);

                    // Calculate remaining credit card charge: 3000 - 2000 = 1000
                    creditCardCharge = chargeAmount - giftCardUsed;

                    // Update gift card balance: "gc2|0"
                    long remainingBalance = balance - giftCardUsed;

                    customerDetail.put(
                        customerId,
                        cardId + "|" + remainingBalance
                    );
                }

                // Construct output: list the card only if it paid something
                if (giftCardUsed > 0) {
                    result[i] = creditCardCharge + "," +
                                cardId + ":" + giftCardUsed;
                } else {
                    result[i] = String.valueOf(creditCardCharge);
                }
            }
        }

        return result;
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
        check("official 1", processEvents(new String[]{"1,ADD_GIFTCARD,cust1,gc1,5000,10", "2,ADD_GIFTCARD,cust2,gc2,2000,15",
                "3,CHARGE,chg1,cust2,3000,10000", "4,CHARGE,chg2,cust1,3000,10000"}),
                new String[]{"", "", "1000,gc2:2000", "0,gc1:3000"});
        check("official 2 (no card)", processEvents(new String[]{"1,CHARGE,c1,alice,1250,94105"}), new String[]{"1250"});
        check("official 3 (card runs out)", processEvents(new String[]{"1,ADD_GIFTCARD,alice,g1,2550,50",
                "2,CHARGE,c1,alice,1025,10000", "3,CHARGE,c2,alice,2000,10000"}), new String[]{"", "0,g1:1025", "475,g1:1525"});

        // Extra edge cases
        check("card exactly covers the charge", processEvents(new String[]{"1,ADD_GIFTCARD,a,g,500,9", "2,CHARGE,c,a,500,1"}),
                new String[]{"", "0,g:500"});
        check("empty card is not listed", processEvents(new String[]{"1,ADD_GIFTCARD,a,g,500,9", "2,CHARGE,c,a,500,1",
                "3,CHARGE,d,a,100,1"}), new String[]{"", "0,g:500", "100"});
        check("new card after the old one is empty", processEvents(new String[]{"1,ADD_GIFTCARD,a,g1,100,9", "2,CHARGE,c,a,300,1",
                "3,ADD_GIFTCARD,a,g2,50,9", "4,CHARGE,d,a,20,1"}), new String[]{"", "200,g1:100", "", "0,g2:20"});
        check("a zero add doesn't replace the active card", processEvents(new String[]{"1,ADD_GIFTCARD,a,g1,100,9",
                "2,ADD_GIFTCARD,a,g2,0,9", "3,CHARGE,c,a,30,1"}), new String[]{"", "", "0,g1:30"});
        check("customers don't share cards", processEvents(new String[]{"1,ADD_GIFTCARD,a,g,100,9", "2,CHARGE,c,b,30,1"}),
                new String[]{"", "30"});
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
