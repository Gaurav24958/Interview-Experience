import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/*
 * Running example used in every comment below (official example 1):
 *
 *   events         = "1,ADD_GIFTCARD,cust1,gc1,5000,10"
 *                    "2,CHARGE,chg1,cust1,15000,90210"
 *   surchargeRates = "80000-89999:0.02", "90000-99999:0.05"
 *   output         = "", "10500,gc1:5000"
 *
 *   gc1 pays 5000; the credit card pays the other 10000 + 5% surcharge = 10500.
 */
public class SplitTenderPart3 {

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

                // Construct output: "10500" + ",gc1:5000"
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
        check("official 1", processEvents(new String[]{"1,ADD_GIFTCARD,cust1,gc1,5000,10", "2,CHARGE,chg1,cust1,15000,90210"},
                new String[]{"80000-89999:0.02", "90000-99999:0.05"}), new String[]{"", "10500,gc1:5000"});
        check("official 2", processEvents(new String[]{"1,ADD_GIFTCARD,alice,g1,1000,3", "2,CHARGE,c1,alice,500,90210",
                "3,CHARGE,c2,alice,1000,90210"}, new String[]{"90000-99999:0.05"}), new String[]{"", "0,g1:500", "1050"});

        // Extra edge cases
        check("zip on a range edge counts; outside -> 0%", processEvents(new String[]{"1,CHARGE,c,a,1000,90000",
                "2,CHARGE,d,a,1000,99999", "3,CHARGE,e,a,1000,89999"}, new String[]{"90000-99999:0.10"}),
                new String[]{"1100", "1100", "1000"});
        check("gift card portion is not surcharged", processEvents(new String[]{"1,ADD_GIFTCARD,a,g,1000,9", "2,CHARGE,c,a,1000,90210"},
                new String[]{"90000-99999:0.05"}), new String[]{"", "0,g:1000"});
        check("zip with a leading zero", processEvents(new String[]{"1,CHARGE,c,a,2000,01234"}, new String[]{"01000-01999:0.02"}),
                new String[]{"2040"});
        check("no ranges at all", processEvents(new String[]{"1,CHARGE,c,a,2000,90210"}, new String[]{}), new String[]{"2000"});
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
