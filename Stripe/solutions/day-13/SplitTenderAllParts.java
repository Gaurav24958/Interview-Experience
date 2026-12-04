import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/*
 * Split Tender, Parts 1-4 in ONE file.
 *
 * HOW TO BUILD IT IN THE INTERVIEW: each list below is exactly the NEW code to type for that part.
 * In the code, single new lines end with  // [P2] NEW  and new blocks sit between
 * // ===== [P3] NEW ===== ... // ===== end [P3] =====  markers. "CHANGE" = edit a line you already have.
 *
 * PART 1  gift card pays first, the credit card pays the rest   (write every untagged line)
 *   - customerCards map, result array filled with "", the loop over events, split(",")
 *   - ADD_GIFTCARD: customerId, cardId, amount, validBefore  ->  addCard(...)
 *   - CHARGE: customerId, chargeAmount, remaining = chargeAmount, cardsUsed TreeMap,
 *             loop the customer's cards: used = min(balance, remaining), update balance + remaining
 *             creditCardCharge = remaining;   build "credit,card:used,..."
 *   - helper addCard(...)
 *   (Part 1 signature is processEvents(String[] events); the surchargeRates parameter comes in Part 3)
 *
 * PART 2  cards expire; earliest expiry first, same expiry -> smaller id
 *   + long time = Long.parseLong(transaction[0]);
 *   + if (time >= validBefore) { continue; }        first thing inside the validBefore loop
 *   (nothing else: the two TreeMaps from Part 1 already give the right spending and output order)
 *
 * PART 3  surcharge on the credit card part only
 *   + parameter  String[] surchargeRates
 *   + the surcharges TreeMap block at the top of the method
 *   + int zip = Integer.parseInt(transaction[5]);
 *   ~ CHANGE  long creditCardCharge = remaining;
 *         to  long creditCardCharge = remaining + surcharge(remaining, zip, surcharges);
 *   + helper surcharge(...)
 *
 * PART 4  refunds
 *   + Map<String, String> chargeDetail = new HashMap<>();
 *   + String chargeId = transaction[2];                         in CHARGE
 *   + chargeDetail.put(chargeId, customerId + "|" + creditCardCharge);   after the credit card amount
 *   + the whole  else if (REFUND)  branch
 *
 * Example (official Part 4): "1,ADD_GIFTCARD,cust1,gc1,5000,10", "2,CHARGE,chg1,cust1,15000,90210",
 *          "3,REFUND,chg1,12000", rates "90000-99999:0.05"  ->  "", "10500,gc1:5000", "10500,1500"
 */
public class SplitTenderAllParts {

    public static String[] processEvents(String[] events, String[] surchargeRates) {

        // ===== [P3] NEW =====
        // START_ZIP -> END_ZIP | RATE      e.g. 90000 -> "99999|0.05"
        TreeMap<Integer, String> surcharges = new TreeMap<>();
        for (String rate : surchargeRates) {
            String[] zipsAndRate = rate.split(":");          // "90000-99999", "0.05"
            String[] zips = zipsAndRate[0].split("-");       // "90000", "99999"
            surcharges.put(Integer.parseInt(zips[0]), zips[1] + "|" + zipsAndRate[1]);
        }
        // ===== end [P3] =====

        // CUSTOMER_ID -> ( VALID_BEFORE -> ( CARD_ID -> BALANCE ) )   e.g. cust1 -> {10 -> {gc1 -> 5000}}
        // The two TreeMaps give the spending order for free: earliest expiry, then smaller card id.
        Map<String, TreeMap<Long, TreeMap<String, Long>>> customerCards = new HashMap<>();

        // CHARGE_ID -> CUSTOMER_ID | CREDIT_CARD_CHARGE   (a REFUND only gives the charge id)
        Map<String, String> chargeDetail = new HashMap<>();          // [P4] NEW

        String[] result = new String[events.length];
        Arrays.fill(result, "");                             // ADD_GIFTCARD answers ""

        for (int i = 0; i < events.length; i++) {

            String[] transaction = events[i].split(",");
            long time = Long.parseLong(transaction[0]);      // [P2] NEW

            if (transaction[1].equals("ADD_GIFTCARD")) {

                // "1,ADD_GIFTCARD,cust1,gc1,5000,10" -> customerCards {cust1 -> {10 -> {gc1 -> 5000}}}
                String customerId = transaction[2];
                String cardId = transaction[3];
                long amount = Long.parseLong(transaction[4]);
                long validBefore = Long.parseLong(transaction[5]);

                addCard(customerCards, customerId, validBefore, cardId, amount);

            } else if (transaction[1].equals("CHARGE")) {

                // "2,CHARGE,chg1,cust1,15000,90210" -> "10500,gc1:5000"
                String chargeId = transaction[2];            // [P4] NEW
                String customerId = transaction[3];
                long chargeAmount = Long.parseLong(transaction[4]);
                int zip = Integer.parseInt(transaction[5]);  // [P3] NEW

                long remaining = chargeAmount;

                // CARD_ID -> AMOUNT_USED   (TreeMap so the output lists cards in id order)
                TreeMap<String, Long> cardsUsed = new TreeMap<>();

                if (customerCards.containsKey(customerId)) {
                    for (long validBefore : customerCards.get(customerId).keySet()) {

                        // ===== [P2] NEW: expired when time >= valid_before =====
                        if (time >= validBefore) {
                            continue;
                        }
                        // ===== end [P2] =====

                        TreeMap<String, Long> cards = customerCards.get(customerId).get(validBefore);
                        for (String cardId : cards.keySet()) {
                            long balance = cards.get(cardId);

                            // Gift card pays what it can: min(5000, 15000) = 5000
                            long giftCardUsed = Math.min(balance, remaining);

                            if (giftCardUsed > 0) {
                                cards.put(cardId, balance - giftCardUsed);
                                remaining = remaining - giftCardUsed;
                                cardsUsed.put(cardId, giftCardUsed);
                            }
                        }
                    }
                }

                // The rest goes on the credit card.
                // Part 1-2:          long creditCardCharge = remaining;
                // [P3] CHANGE it to: plus the surcharge on that part: 10000 + 5% = 10500
                long creditCardCharge = remaining + surcharge(remaining, zip, surcharges);

                chargeDetail.put(chargeId, customerId + "|" + creditCardCharge);   // [P4] NEW

                // "10500" + ",gc1:5000"  (only cards that actually paid are listed)
                String output = String.valueOf(creditCardCharge);
                for (String cardId : cardsUsed.keySet()) {
                    output = output + "," + cardId + ":" + cardsUsed.get(cardId);
                }
                result[i] = output;

            // ===== [P4] NEW: the whole REFUND branch =====
            } else if (transaction[1].equals("REFUND")) {

                // "3,REFUND,chg1,12000" (chg1 -> "cust1|10500") -> "10500,1500"
                String chargeId = transaction[2];
                long refundAmount = Long.parseLong(transaction[3]);

                String[] details = chargeDetail.get(chargeId).split("\\|");
                String customerId = details[0];
                long creditCardCharge = Long.parseLong(details[1]);

                // Real money first, up to what the credit card actually paid
                long creditCardRefund = Math.min(refundAmount, creditCardCharge);

                // The rest becomes a never-expiring card. Long.MAX_VALUE is the biggest key,
                // so this card is spent after every dated card.
                long giftCardRefund = refundAmount - creditCardRefund;
                if (giftCardRefund > 0) {
                    addCard(customerCards, customerId, Long.MAX_VALUE, "REFUND_" + chargeId, giftCardRefund);
                }

                result[i] = creditCardRefund + "," + giftCardRefund;
            }
            // ===== end [P4] =====
        }

        return result;
    }

    // cust1, 10, gc1, 5000 -> customerCards {cust1 -> {10 -> {gc1 -> 5000}}}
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

    // ===== [P3] NEW helper =====
    // 10000, zip 90210, {90000 -> "99999|0.05"} -> 500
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
        return exact.setScale(0, RoundingMode.FLOOR).longValueExact();
    }
    // ===== end [P3] =====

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
        check("Part 1 official", processEvents(new String[]{"1,ADD_GIFTCARD,cust1,gc1,5000,10", "2,ADD_GIFTCARD,cust2,gc2,2000,15",
                "3,CHARGE,chg1,cust2,3000,10000", "4,CHARGE,chg2,cust1,3000,10000"}, none),
                new String[]{"", "", "1000,gc2:2000", "0,gc1:3000"});
        check("Part 2 official", processEvents(new String[]{"1,ADD_GIFTCARD,cust1,gc1,5000,10", "2,ADD_GIFTCARD,cust1,gc2,4000,5",
                "3,CHARGE,chg1,cust1,6000,10000", "11,CHARGE,chg2,cust1,1000,10000"}, none),
                new String[]{"", "", "0,gc1:2000,gc2:4000", "1000"});
        check("Part 3 official", processEvents(new String[]{"1,ADD_GIFTCARD,cust1,gc1,5000,10", "2,CHARGE,chg1,cust1,15000,90210"},
                new String[]{"80000-89999:0.02", "90000-99999:0.05"}), new String[]{"", "10500,gc1:5000"});
        check("Part 4 official", processEvents(new String[]{"1,ADD_GIFTCARD,cust1,gc1,5000,10", "2,CHARGE,chg1,cust1,15000,90210",
                "3,REFUND,chg1,12000"}, new String[]{"90000-99999:0.05"}), new String[]{"", "10500,gc1:5000", "10500,1500"});
        check("no gift card -> all on credit card", processEvents(new String[]{"1,CHARGE,c,a,700,10000"}, none), new String[]{"700"});
        check("refund card used after dated cards", processEvents(new String[]{"1,ADD_GIFTCARD,a,g,500,9", "2,CHARGE,c,a,800,10000",
                "3,REFUND,c,800", "4,ADD_GIFTCARD,a,h,100,50", "5,CHARGE,d,a,300,10000"}, none),
                new String[]{"", "300,g:500", "300,500", "", "0,REFUND_c:200,h:100"});
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
