import java.util.*;

public class VolumeDiscountFees {

    public static String[] calculateDiscountedFees(String csvData, String[][] countryFees) {
        // ---------- Step 1: load the fee table into a map ----------
        // Key "country|provider", value {rateBps, fixedCents}.
        // e.g. "ie|card" -> {190, 20}. The "|" stops "i"+"ecard" and "ie"+"card" from clashing.
        Map<String, int[]> feeTable = new HashMap<>();
        for (String[] row : countryFees) {
            String key = row[0] + "|" + row[1];
            int rateBps = Integer.parseInt(row[2]);
            int fixedCents = Integer.parseInt(row[3]);
            feeTable.put(key, new int[]{rateBps, fixedCents});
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
        int merchantCol = col.get("merchant_id");
        int countryCol = col.get("buyer_country");
        int typeCol = col.get("transaction_type");
        int providerCol = col.get("payment_provider");
        int statusCol = col.get("status");

        // ---------- Step 3: process rows IN ORDER, remembering each merchant's count ----------
        // merchant -> number of SUCCESSFUL payments seen so far.
        Map<String, Integer> successCount = new HashMap<>();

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
            String merchant = f[merchantCol];
            String country = f[countryCol];
            String type = f[typeCol];
            String provider = f[providerCol];
            String status = f[statusCol];

            long fee = 0;    // failed / pending: fee 0, and the count is NOT changed
            if (status.equals("payment_completed")) {
                // READ: how many successful payments did this merchant make BEFORE this one?
                int before = 0;
                if (successCount.containsKey(merchant)) {
                    before = successCount.get(merchant);
                }

                // DECIDE: this payment is number (before + 1). That number picks the discount.
                int paymentNumber = before + 1;
                int discountPercent = discountFor(paymentNumber);

                int[] rule = findRule(feeTable, country, provider);
                fee = discountedFee(amount, rule[0], rule[1], discountPercent);

                // UPDATE: only now add this payment to the merchant's count.
                successCount.put(merchant, paymentNumber);
            }

            output.add(id + "," + type + "," + provider + "," + fee);
        }

        return output.toArray(new String[0]);
    }

    // The discount table, written as plain if/else so the boundaries are easy to check.
    //   payments 1-10 -> 0%,  11-50 -> 10%,  51-100 -> 15%,  101+ -> 20%
    private static int discountFor(int paymentNumber) {
        if (paymentNumber <= 10) {
            return 0;
        } else if (paymentNumber <= 50) {
            return 10;
        } else if (paymentNumber <= 100) {
            return 15;
        } else {
            return 20;
        }
    }

    // Use the country's own rule if there is one, otherwise the "default" rule.
    private static int[] findRule(Map<String, int[]> feeTable, String country, String provider) {
        int[] rule = feeTable.get(country + "|" + provider);
        if (rule == null) {
            rule = feeTable.get("default" + "|" + provider);
        }
        if (rule == null) {
            throw new IllegalArgumentException("No fee rule for provider: " + provider);
        }
        return rule;
    }

    // The spec says: apply the discount FIRST, round down LAST.
    //   exact fee = (amount * rateBps / 10000 + fixed) * (100 - discount) / 100
    // To stay exact with whole numbers, multiply everything up first and divide once at the end:
    //   base fee * 10000         = amount * rateBps + fixed * 10000
    //   discounted fee * 1000000 = (amount * rateBps + fixed * 10000) * (100 - discount)
    // One integer division by 1,000,000 at the end is the "round down".
    private static long discountedFee(long amount, int rateBps, int fixedCents, int discountPercent) {
        long baseTimes10000 = amount * rateBps + (long) fixedCents * 10000;
        long discountedTimes1000000 = baseTimes10000 * (100 - discountPercent);
        return discountedTimes1000000 / 1000000;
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

    static final String HEADER = "id,reference,amount,currency,date,merchant_id,buyer_country,transaction_type,payment_provider,status";
    static final String[][] FULL_TABLE = {
            {"ie", "card", "190", "20"}, {"ie", "klarna", "250", "40"}, {"ie", "bank_transfer", "60", "0"},
            {"de", "card", "250", "25"}, {"de", "klarna", "300", "45"}, {"de", "bank_transfer", "70", "0"},
            {"fr", "card", "270", "28"}, {"fr", "klarna", "320", "48"}, {"fr", "bank_transfer", "80", "0"},
            {"default", "card", "290", "30"}, {"default", "klarna", "350", "50"}, {"default", "bank_transfer", "80", "0"}};

    // n completed payments of `amount` for merchant m in country `country`, ids t1..tn
    static String rows(int from, int n, String merchant, String country, int amount, String status) {
        StringBuilder sb = new StringBuilder();
        for (int i = from; i < from + n; i++) {
            sb.append("\nt").append(i).append(",").append(i).append(",").append(amount)
              .append(",eur,2025-01-01,").append(merchant).append(",").append(country)
              .append(",payment,card,").append(status);
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        check("official example 1", calculateDiscountedFees(HEADER + "\n"
                + "py_1,1,1000,eur,2024-12-24,acct_1,ie,payment,card,payment_completed\n"
                + "py_2,2,2500,eur,2024-12-24,acct_2,de,payment,card,payment_failed\n"
                + "py_3,3,3400,eur,2024-12-25,acct_2,ie,payment,klarna,payment_completed\n"
                + "py_4,4,5000,eur,2024-12-25,acct_1,fr,payment,bank_transfer,payment_completed\n"
                + "py_5,5,2000,eur,2024-12-26,acct_1,ie,payment,card,payment_pending", FULL_TABLE),
                new String[]{"id,transaction_type,payment_provider,fee", "py_1,payment,card,39", "py_2,payment,card,0",
                        "py_3,payment,klarna,125", "py_4,payment,bank_transfer,40", "py_5,payment,card,0"});

        String[][] small = {{"ie", "card", "190", "20"}, {"default", "card", "290", "30"},
                {"default", "klarna", "350", "50"}, {"default", "bank_transfer", "80", "0"}};
        String[] want2 = new String[12];
        want2[0] = "id,transaction_type,payment_provider,fee";
        for (int i = 1; i <= 10; i++) want2[i] = "t" + i + ",payment,card,59";
        want2[11] = "t11,payment,card,35";
        check("official example 2 (11th success gets 10% off)",
                calculateDiscountedFees(HEADER + rows(1, 10, "m1", "us", 1000, "payment_completed")
                        + rows(11, 1, "m1", "ie", 1000, "payment_completed"), small), want2);

        // Extra edge cases
        // Spec math: 1500 ie card, base 48.5; as the 11th success, 48.5 * 0.9 = 43.65 -> 43
        String[] got3 = calculateDiscountedFees(HEADER + rows(1, 11, "m1", "ie", 1500, "payment_completed"), small);
        check("spec math: 1500 ie card -> 48 undiscounted, 43 as the 11th success",
                new String[]{got3[1], got3[11]}, new String[]{"t1,payment,card,48", "t11,payment,card,43"});

        // 10 successes + 1 failed + 1 success: the failed one doesn't count, the 12th row is success #11
        String[] got4 = calculateDiscountedFees(HEADER + rows(1, 10, "m1", "ie", 1500, "payment_completed")
                + rows(11, 1, "m1", "ie", 1500, "payment_failed")
                + rows(12, 1, "m1", "ie", 1500, "payment_completed"), small);
        check("failed payment is fee 0 and not counted; next success is #11 -> 43",
                new String[]{got4[10], got4[11], got4[12]},
                new String[]{"t10,payment,card,48", "t11,payment,card,0", "t12,payment,card,43"});

        // Tier boundaries: payment #50 -> 10%, #51 -> 15%, #100 -> 15%, #101 -> 20%
        String[] got5 = calculateDiscountedFees(HEADER + rows(1, 101, "m1", "de", 10000, "payment_completed"), FULL_TABLE);
        // de card base = 10000 * 2.5% + 25 = 275
        check("boundaries #10/#11/#50/#51/#100/#101",
                new String[]{got5[10], got5[11], got5[50], got5[51], got5[100], got5[101]},
                new String[]{"t10,payment,card,275", "t11,payment,card,247", "t50,payment,card,247",
                        "t51,payment,card,233", "t100,payment,card,233", "t101,payment,card,220"});

        // Counts are per merchant
        String[] got6 = calculateDiscountedFees(HEADER + rows(1, 10, "m1", "de", 10000, "payment_completed")
                + rows(11, 1, "m2", "de", 10000, "payment_completed"), FULL_TABLE);
        check("another merchant starts at count 0", new String[]{got6[11]}, new String[]{"t11,payment,card,275"});

        // Unknown country falls back to default
        check("unknown country uses default", calculateDiscountedFees(HEADER + rows(1, 1, "m1", "jp", 1000, "payment_completed"), FULL_TABLE),
                new String[]{"id,transaction_type,payment_provider,fee", "t1,payment,card,59"});

        System.out.println(passed + " passed, " + failed + " failed");
    }
}
