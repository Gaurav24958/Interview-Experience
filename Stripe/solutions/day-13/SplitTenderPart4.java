import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/*
 * Running example used in every comment below (official example 4):
 *
 *   events         = "1,ADD_GIFTCARD,cust1,gc1,5000,10"
 *                    "2,CHARGE,chg1,cust1,15000,90210"
 *                    "3,REFUND,chg1,12000"
 *   surchargeRates = "90000-99999:0.05"
 *   output         = "", "10500,gc1:5000", "10500,1500"
 *
 *   chg1: gc1 pays 5000, the credit card pays 10000 + 5% = 10500.
 *   Refund 12000: 10500 back to the credit card, the other 1500 as a new card REFUND_chg1.
 */
public class SplitTenderPart4 {

    public static String[] processEvents(String[] events, String[] surchargeRates) {

        // START_ZIP -> END_ZIP | RATE
        // e.g. 90000 -> "99999|0.05"
        TreeMap<Integer, String> surcharges = new TreeMap<>();
        for (String rate : surchargeRates) {
            String[] zipsAndRate = rate.split(":");          // "90000-99999", "0.05"
            String[] zips = zipsAndRate[0].split("-");       // "90000", "99999"
            surcharges.put(Integer.parseInt(zips[0]), zips[1] + "|" + zipsAndRate[1]);
        }

        // CUSTOMER_ID -> ( VALID_BEFORE -> ( CARD_ID -> BALANCE ) )
        // e.g. cust1 -> {10 -> {gc1 -> 5000}}
        // Both inner maps are TreeMaps, so walking them gives the spending order:
        // earliest expiry first, and for the same expiry the smaller card id first.
        Map<String, TreeMap<Long, TreeMap<String, Long>>> customerCards = new HashMap<>();

        // CHARGE_ID -> CUSTOMER_ID | CREDIT_CARD_CHARGE   (a REFUND only gives us the charge id)
        // e.g. chg1 -> "cust1|10500"
        Map<String, String> chargeDetail = new HashMap<>();

        String[] result = new String[events.length];
        Arrays.fill(result, "");

        for (int i = 0; i < events.length; i++) {

            String[] transaction = events[i].split(",");
            long time = Long.parseLong(transaction[0]);

            if (transaction[1].equals("ADD_GIFTCARD")) {

                // Input:  "1,ADD_GIFTCARD,cust1,gc1,5000,10"
                // Output: customerCards {cust1 -> {10 -> {gc1 -> 5000}}}
                String customerId = transaction[2];
                String cardId = transaction[3];
                long amount = Long.parseLong(transaction[4]);
                long validBefore = Long.parseLong(transaction[5]);

                addCard(customerCards, customerId, validBefore, cardId, amount);

            } else if (transaction[1].equals("CHARGE")) {

                // Input:  "2,CHARGE,chg1,cust1,15000,90210"
                // Output: "10500,gc1:5000"
                String chargeId = transaction[2];
                String customerId = transaction[3];
                long chargeAmount = Long.parseLong(transaction[4]);
                int zip = Integer.parseInt(transaction[5]);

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

                            // Calculate gift card deduction: min(5000, 15000) = 5000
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

                // Remaining goes to the credit card, plus the zip's surcharge
                // 10000 left, zip 90210 -> 5% -> 10000 + 500 = 10500
                long creditCardCharge = remaining + surcharge(remaining, zip, surcharges);

                chargeDetail.put(chargeId, customerId + "|" + creditCardCharge);

                // Construct output: "10500" + ",gc1:5000"
                String output = String.valueOf(creditCardCharge);
                for (String cardId : cardsUsed.keySet()) {
                    output = output + "," + cardId + ":" + cardsUsed.get(cardId);
                }
                result[i] = output;

            } else if (transaction[1].equals("REFUND")) {

                // Input:  "3,REFUND,chg1,12000"   (chg1 -> "cust1|10500")
                // Output: 10500 back to the credit card, 1500 as card REFUND_chg1 -> "10500,1500"
                String chargeId = transaction[2];
                long refundAmount = Long.parseLong(transaction[3]);

                String[] details = chargeDetail.get(chargeId).split("\\|");
                String customerId = details[0];
                long creditCardCharge = Long.parseLong(details[1]);

                // Real money first, up to what the credit card actually paid
                long creditCardRefund = Math.min(refundAmount, creditCardCharge);

                // The rest becomes store credit on a card that never expires.
                // Long.MAX_VALUE is the biggest key, so this card is spent after every dated card.
                long giftCardRefund = refundAmount - creditCardRefund;
                if (giftCardRefund > 0) {
                    addCard(customerCards, customerId, Long.MAX_VALUE, "REFUND_" + chargeId, giftCardRefund);
                }

                result[i] = creditCardRefund + "," + giftCardRefund;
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

    // Input:  10000, zip 90210, surcharges {90000 -> "99999|0.05"}   Output: 500
    // floorEntry = the range with the biggest start <= zip; it counts only if zip <= its end.
    private static long surcharge(long amount, int zip, TreeMap<Integer, String> surcharges) {
        Map.Entry<Integer, String> range = surcharges.floorEntry(zip);
        if (range == null) {
            return 0;
        }
        String[] endAndRate = range.getValue().split("\\|");
        if (zip > Integer.parseInt(endAndRate[0])) {
            return 0;                                        // zip is past the end of that range
        }
        BigDecimal exact = new BigDecimal(amount).multiply(new BigDecimal(endAndRate[1]));
        return exact.setScale(0, RoundingMode.FLOOR).longValueExact();   // always whole, per the question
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
        String[] none = {};
        check("official 1 (basic)", processEvents(new String[]{"1,ADD_GIFTCARD,cust1,gc1,5000,10", "2,ADD_GIFTCARD,cust2,gc2,2000,15",
                "3,CHARGE,chg1,cust2,3000,10000", "4,CHARGE,chg2,cust1,3000,10000"}, none),
                new String[]{"", "", "1000,gc2:2000", "0,gc1:3000"});
        check("official 2 (expiry order)", processEvents(new String[]{"1,ADD_GIFTCARD,cust1,gc1,5000,10", "2,ADD_GIFTCARD,cust1,gc2,4000,5",
                "3,CHARGE,chg1,cust1,6000,10000", "11,CHARGE,chg2,cust1,1000,10000"}, none),
                new String[]{"", "", "0,gc1:2000,gc2:4000", "1000"});
        check("official 3 (surcharge)", processEvents(new String[]{"1,ADD_GIFTCARD,cust1,gc1,5000,10", "2,CHARGE,chg1,cust1,15000,90210"},
                new String[]{"80000-89999:0.02", "90000-99999:0.05"}), new String[]{"", "10500,gc1:5000"});
        check("official 4 (refund)", processEvents(new String[]{"1,ADD_GIFTCARD,cust1,gc1,5000,10", "2,CHARGE,chg1,cust1,15000,90210",
                "3,REFUND,chg1,12000"}, new String[]{"90000-99999:0.05"}), new String[]{"", "10500,gc1:5000", "10500,1500"});

        // Extra edge cases
        check("refund smaller than the card payment: no new card", processEvents(new String[]{"1,CHARGE,c,a,1000,10000",
                "2,REFUND,c,400", "3,CHARGE,d,a,100,10000"}, none), new String[]{"1000", "400,0", "100"});
        check("refund card is used AFTER dated cards", processEvents(new String[]{"1,ADD_GIFTCARD,a,g,500,9", "2,CHARGE,c,a,800,10000",
                "3,REFUND,c,800", "4,ADD_GIFTCARD,a,h,100,50", "5,CHARGE,d,a,300,10000"}, none),
                new String[]{"", "300,g:500", "300,500", "", "0,REFUND_c:200,h:100"});
        check("refund card never expires", processEvents(new String[]{"1,ADD_GIFTCARD,a,g,500,9", "2,CHARGE,c,a,500,10000",
                "3,REFUND,c,500", "999999999,CHARGE,d,a,200,10000"}, none),
                new String[]{"", "0,g:500", "0,500", "0,REFUND_c:200"});
        check("expires exactly at valid_before", processEvents(new String[]{"1,ADD_GIFTCARD,a,g,500,5", "5,CHARGE,c,a,100,10000"}, none),
                new String[]{"", "100"});
        check("same expiry -> smaller id first", processEvents(new String[]{"1,ADD_GIFTCARD,a,b2,100,9", "1,ADD_GIFTCARD,a,b1,100,9",
                "2,CHARGE,c,a,150,10000"}, none), new String[]{"", "", "0,b1:100,b2:50"});
        check("zip on a range edge counts; outside -> 0%", processEvents(new String[]{"1,CHARGE,c,a,1000,90000",
                "2,CHARGE,d,a,1000,99999", "3,CHARGE,e,a,1000,89999"}, new String[]{"90000-99999:0.10"}),
                new String[]{"1100", "1100", "1000"});
        check("gift card portion is not surcharged", processEvents(new String[]{"1,ADD_GIFTCARD,a,g,1000,9", "2,CHARGE,c,a,1000,90210"},
                new String[]{"90000-99999:0.05"}), new String[]{"", "0,g:1000"});
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
