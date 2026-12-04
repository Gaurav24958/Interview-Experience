import java.util.*;

public class FeeWaiver {

    // Fees are waived once a merchant/provider pair has ALREADY done more than this much volume.
    private static final long WAIVER_THRESHOLD = 10000;

    public static String[] calculateFeesWithWaiver(String csvData, String[] feeRules) {
        // ---------- Step 1: load the fee rules ----------
        // Each rule is "provider,rate,fixed", e.g. "card,0.02,30".
        // The rate is a decimal like "0.02" or "0.005". We turn it into a FRACTION of two whole
        // numbers (2/100, 5/1000) so the maths stays exact: no double, no rounding errors.
        Map<String, long[]> rules = new HashMap<>();   // provider -> {rateTop, rateBottom, fixed}
        for (String rule : feeRules) {
            String[] parts = rule.split(",", -1);
            String provider = parts[0].trim();
            long[] rate = decimalToFraction(parts[1].trim());
            long fixed = Long.parseLong(parts[2].trim());
            rules.put(provider, new long[]{rate[0], rate[1], fixed});
        }

        // ---------- Step 2: read the CSV header ----------
        String[] lines = csvData.split("\n");
        String[] header = lines[0].trim().split(",", -1);
        Map<String, Integer> col = new HashMap<>();
        for (int i = 0; i < header.length; i++) {
            col.put(header[i], i);
        }
        int idCol = col.get("id");
        int amountCol = col.get("amount");
        int typeCol = col.get("transaction_type");
        int providerCol = col.get("payment_provider");
        int statusCol = col.get("status");
        int merchantCol = col.get("merchant_id");

        // ---------- Step 3: process rows in order ----------
        // "merchant|provider" -> total amount of EARLIER completed payments for that pair.
        Map<String, Long> volume = new HashMap<>();

        List<String> output = new ArrayList<>();
        output.add("id,transaction_type,payment_provider,fee");

        for (int i = 1; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] f = line.split(",", -1);

            String id = f[idCol];
            long amount = Long.parseLong(f[amountCol].trim());
            String type = f[typeCol];
            String provider = f[providerCol];
            String status = f[statusCol];
            String merchant = f[merchantCol];

            long fee = 0;    // non-completed: fee 0, and volume is NOT changed
            if (status.equals("payment_completed")) {
                String key = merchant + "|" + provider;

                // READ: volume from EARLIER completed payments only (this one isn't added yet).
                long earlierVolume = 0;
                if (volume.containsKey(key)) {
                    earlierVolume = volume.get(key);
                }

                // DECIDE: "strictly greater than 10000" means >, not >=.
                if (earlierVolume > WAIVER_THRESHOLD) {
                    fee = 0;                                  // waived
                } else {
                    fee = ordinaryFee(amount, rules.get(provider));
                }

                // UPDATE: only now add this payment to the pair's volume.
                // So the payment that first pushes the total over 10000 is still charged.
                volume.put(key, earlierVolume + amount);
            }

            output.add(id + "," + type + "," + provider + "," + fee);
        }

        return output.toArray(new String[0]);
    }

    // floor(amount * rate + fixed), with rate = rateTop / rateBottom.
    // amount * rateTop / rateBottom is integer division, so it rounds down. Adding the whole-number
    // fixed fee afterwards gives the same result as rounding the whole sum down.
    private static long ordinaryFee(long amount, long[] rule) {
        long rateTop = rule[0];
        long rateBottom = rule[1];
        long fixed = rule[2];
        return amount * rateTop / rateBottom + fixed;
    }

    // Turns a decimal string into {top, bottom}:
    //   "0.02"  -> {2, 100}       "0.005" -> {5, 1000}       "1" -> {1, 1}       "1.5" -> {15, 10}
    // How: remove the dot to get the top number; the bottom is 10 to the power of
    // (how many digits came after the dot).
    private static long[] decimalToFraction(String text) {
        int dot = text.indexOf('.');
        if (dot == -1) {
            return new long[]{Long.parseLong(text), 1};   // a whole number, e.g. "1"
        }
        String digitsBefore = text.substring(0, dot);
        String digitsAfter = text.substring(dot + 1);

        long top = Long.parseLong(digitsBefore + digitsAfter);   // "0" + "02" -> "002" -> 2
        long bottom = 1;
        for (int i = 0; i < digitsAfter.length(); i++) {
            bottom = bottom * 10;
        }
        return new long[]{top, bottom};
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

    static final String HEADER = "id,amount,transaction_type,payment_provider,status,merchant_id";
    static final String OUT = "id,transaction_type,payment_provider,fee";

    public static void main(String[] args) {
        check("official example 1", calculateFeesWithWaiver(HEADER + "\n"
                + "p1,6000,payment,card,payment_completed,m1\n"
                + "p2,5000,payment,card,payment_completed,m1\n"
                + "p3,100,payment,card,payment_completed,m1\n"
                + "p4,100,payment,card,payment_completed,m2", new String[]{"card,0.02,30"}),
                new String[]{OUT, "p1,payment,card,150", "p2,payment,card,130", "p3,payment,card,0", "p4,payment,card,32"});
        check("official example 2", calculateFeesWithWaiver(HEADER + "\n"
                + "a,11000,payment,card,payment_completed,m1\n"
                + "b,500,payment,bank,payment_completed,m1\n"
                + "c,100,payment,card,payment_failed,m1\n"
                + "d,100,payment,card,payment_completed,m1", new String[]{"card,0.01,10", "bank,0.005,0"}),
                new String[]{OUT, "a,payment,card,120", "b,payment,bank,2", "c,payment,card,0", "d,payment,card,0"});

        // Extra edge cases
        check("earlier volume EXACTLY 10000 is not waived (strictly greater)", calculateFeesWithWaiver(HEADER + "\n"
                + "a,10000,payment,card,payment_completed,m1\n"
                + "b,100,payment,card,payment_completed,m1\n"
                + "c,100,payment,card,payment_completed,m1", new String[]{"card,0.02,30"}),
                new String[]{OUT, "a,payment,card,230", "b,payment,card,32", "c,payment,card,0"});
        check("failed payments never add volume", calculateFeesWithWaiver(HEADER + "\n"
                + "a,50000,payment,card,payment_failed,m1\n"
                + "b,100,payment,card,payment_completed,m1", new String[]{"card,0.02,30"}),
                new String[]{OUT, "a,payment,card,0", "b,payment,card,32"});
        check("rate 0.29 on 100 is exactly 29 (a double would give 28.999... and floor to 28)",
                calculateFeesWithWaiver(HEADER + "\na,100,payment,card,payment_completed,m1", new String[]{"card,0.29,0"}),
                new String[]{OUT, "a,payment,card,29"});
        check("rate written as a whole number", calculateFeesWithWaiver(HEADER + "\n"
                + "a,7,payment,x,payment_completed,m1", new String[]{"x,1,0"}),
                new String[]{OUT, "a,payment,x,7"});
        check("same merchant, different provider = separate counter", calculateFeesWithWaiver(HEADER + "\n"
                + "a,20000,payment,card,payment_completed,m1\n"
                + "b,100,payment,klarna,payment_completed,m1\n"
                + "c,100,payment,card,payment_completed,m1", new String[]{"card,0.01,0", "klarna,0.01,5"}),
                new String[]{OUT, "a,payment,card,200", "b,payment,klarna,6", "c,payment,card,0"});

        System.out.println(passed + " passed, " + failed + " failed");
    }
}
