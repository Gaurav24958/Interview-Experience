import java.util.*;

public class FeeCalculator {

    // Rates are stored in BASIS POINTS: 1 basis point = 0.01%, so 10000 basis points = 100%.
    //   2.9%  = 290 bps,   3.5% = 350 bps,   0.8% = 80 bps
    // Using whole numbers means no double arithmetic, so no 28.999999 rounding surprises.
    private static final int BPS_DENOMINATOR = 10000;

    public static String[] calculateFees(String csvData) {
        String[] lines = csvData.split("\n");

        // Find each column by its NAME in the header, not by a hard-coded number.
        // If the interviewer reorders or adds columns, the code still works.
        String[] header = lines[0].trim().split(",", -1);
        Map<String, Integer> col = new HashMap<>();
        for (int i = 0; i < header.length; i++) {
            col.put(header[i], i);
        }
        int idCol = col.get("id");
        int amountCol = col.get("amount");
        int countryCol = col.get("buyer_country");
        int typeCol = col.get("transaction_type");
        int providerCol = col.get("payment_provider");
        int statusCol = col.get("status");

        // We don't know how many rows are blank, so collect output in a growable List.
        List<String> output = new ArrayList<>();
        output.add("id,transaction_type,payment_provider,fee");

        // Start at 1 to skip the header.
        for (int i = 1; i < lines.length; i++) {
            String line = lines[i].trim();     // trim() also removes a Windows "\r"
            if (line.isEmpty()) {
                continue;                      // ignore blank lines (e.g. a trailing newline)
            }
            String[] f = line.split(",", -1);

            String id = f[idCol];
            long amount = Long.parseLong(f[amountCol].trim());
            String country = f[countryCol];
            String type = f[typeCol];
            String provider = f[providerCol];
            String status = f[statusCol];

            // Part 2: only successful payments are charged. Failed or pending -> fee 0.
            long fee;
            if (status.equals("payment_completed")) {
                fee = feeFor(amount, provider, country);
            } else {
                fee = 0;
            }

            output.add(id + "," + type + "," + provider + "," + fee);
        }

        return output.toArray(new String[0]);
    }

    // The fee for ONE completed payment: percentage part rounded down, plus the fixed part.
    // Kept separate from the status check, as the question asks ("separate the logic").
    private static long feeFor(long amount, String provider, String country) {
        int rateBps;     // percentage, in basis points
        int fixedCents;  // fixed fee, in cents

        if (country.equals("ie") && provider.equals("card")) {
            rateBps = 190;   fixedCents = 20;      // Ireland card: 1.9% + 20
        } else if (country.equals("ie") && provider.equals("klarna")) {
            rateBps = 250;   fixedCents = 40;      // Ireland klarna: 2.5% + 40
        } else if (provider.equals("card")) {
            rateBps = 290;   fixedCents = 30;      // standard card: 2.9% + 30
        } else if (provider.equals("klarna")) {
            rateBps = 350;   fixedCents = 50;      // standard klarna: 3.5% + 50
        } else if (provider.equals("bank_transfer")) {
            rateBps = 80;    fixedCents = 0;       // bank transfer: 0.8% flat (also in Ireland)
        } else {
            throw new IllegalArgumentException("Unknown payment provider: " + provider);
        }

        // amount * rateBps / 10000 is integer division, which rounds DOWN for positive numbers.
        // Example: 2500 * 290 = 725000, and 725000 / 10000 = 72 (the exact value is 72.5).
        // The fixed part is a whole number, so adding it afterwards gives the same answer as
        // floor(amount * rate + fixed).
        return amount * rateBps / BPS_DENOMINATOR + fixedCents;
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

    public static void main(String[] args) {
        // Official example (Part 2 rules)
        check("official example", calculateFees(HEADER + "\n"
                + "py_1,1,1000,eur,2024-12-24,acct_1,ie,payment,card,payment_completed\n"
                + "py_2,2,2500,eur,2024-12-24,acct_2,de,payment,card,payment_failed\n"
                + "py_3,3,3400,eur,2024-12-25,acct_2,ie,payment,klarna,payment_completed\n"
                + "py_4,4,5000,eur,2024-12-25,acct_1,fr,payment,bank_transfer,payment_completed\n"
                + "py_5,5,2000,eur,2024-12-26,acct_1,ie,payment,card,payment_pending"),
                new String[]{"id,transaction_type,payment_provider,fee", "py_1,payment,card,39", "py_2,payment,card,0",
                        "py_3,payment,klarna,125", "py_4,payment,bank_transfer,40", "py_5,payment,card,0"});

        // Extra edge cases
        check("Part 1 rounding: 2500 card (non-ie) completed -> 102", calculateFees(HEADER + "\n"
                + "py_2,2,2500,eur,2024-12-24,acct_2,de,payment,card,payment_completed"),
                new String[]{"id,transaction_type,payment_provider,fee", "py_2,payment,card,102"});
        check("100 card: 2.9 rounds down to 2, + 30 = 32 (double would give 31)", calculateFees(HEADER + "\n"
                + "a,1,100,eur,2024-12-24,m,de,payment,card,payment_completed"),
                new String[]{"id,transaction_type,payment_provider,fee", "a,payment,card,32"});
        check("Ireland bank transfer uses the standard 0.8%", calculateFees(HEADER + "\n"
                + "a,1,5000,eur,2024-12-24,m,ie,payment,bank_transfer,payment_completed"),
                new String[]{"id,transaction_type,payment_provider,fee", "a,payment,bank_transfer,40"});
        check("amount 0 still pays the fixed fee", calculateFees(HEADER + "\n"
                + "a,1,0,eur,2024-12-24,m,de,payment,klarna,payment_completed"),
                new String[]{"id,transaction_type,payment_provider,fee", "a,payment,klarna,50"});
        check("trailing newline and Windows line endings", calculateFees(HEADER + "\r\n"
                + "a,1,1000,eur,2024-12-24,m,ie,payment,card,payment_completed\r\n"),
                new String[]{"id,transaction_type,payment_provider,fee", "a,payment,card,39"});
        check("large amount does not overflow", calculateFees(HEADER + "\n"
                + "a,1,100000000000,eur,2024-12-24,m,de,payment,card,payment_completed"),
                new String[]{"id,transaction_type,payment_provider,fee", "a,payment,card,2900000030"});

        System.out.println(passed + " passed, " + failed + " failed");
    }
}
