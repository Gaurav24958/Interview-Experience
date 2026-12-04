import java.util.*;

public class ChannelTierFees {

    public static String[] calculateTieredFees(String csvData, String[][] feeTiers) {
        // ---------- Step 1: load the tiers ----------
        // For each "provider|country" pair, keep a TreeMap: minPriorVolume -> {rateBps, fixedFee}.
        // A TreeMap keeps its keys SORTED, so the input order of the tier rows doesn't matter,
        // and floorEntry(v) finds "the biggest threshold that is <= v" in one call (Day 3).
        Map<String, TreeMap<Long, long[]>> tiersByChannel = new HashMap<>();
        for (String[] row : feeTiers) {
            String pair = row[0] + "|" + row[1];
            long minPriorVolume = Long.parseLong(row[2]);
            long rateBps = Long.parseLong(row[3]);
            long fixedFee = Long.parseLong(row[4]);

            TreeMap<Long, long[]> tiers = tiersByChannel.get(pair);
            if (tiers == null) {                       // first tier seen for this pair
                tiers = new TreeMap<>();
                tiersByChannel.put(pair, tiers);
            }
            tiers.put(minPriorVolume, new long[]{rateBps, fixedFee});
        }

        // ---------- Step 2: read the CSV header ----------
        String[] lines = csvData.split("\n");
        String[] header = lines[0].trim().split(",", -1);
        Map<String, Integer> col = new HashMap<>();
        for (int i = 0; i < header.length; i++) {
            col.put(header[i], i);
        }
        int idCol = col.get("id");
        int merchantCol = col.get("merchant_id");
        int providerCol = col.get("payment_provider");
        int countryCol = col.get("buyer_country");
        int statusCol = col.get("status");
        int amountCol = col.get("amount");

        // ---------- Step 3: process rows in order ----------
        // "merchant|provider|country" -> successful volume so far for that exact channel.
        Map<String, Long> volume = new HashMap<>();

        List<String> output = new ArrayList<>();
        output.add("id,fee");

        for (int i = 1; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] f = line.split(",", -1);

            String id = f[idCol];
            String merchant = f[merchantCol];
            String provider = f[providerCol];
            String country = f[countryCol];
            String status = f[statusCol];
            long amount = Long.parseLong(f[amountCol].trim());

            long fee = 0;    // not completed: fee 0, volume unchanged
            if (status.equals("payment_completed")) {
                String channel = merchant + "|" + provider + "|" + country;

                // READ: the volume BEFORE this transaction.
                long priorVolume = 0;
                if (volume.containsKey(channel)) {
                    priorVolume = volume.get(channel);
                }

                // DECIDE: the tier with the greatest threshold that is <= priorVolume.
                // A threshold-0 tier always exists, so floorEntry never returns null here.
                TreeMap<Long, long[]> tiers = tiersByChannel.get(provider + "|" + country);
                long[] tier = tiers.floorEntry(priorVolume).getValue();
                long rateBps = tier[0];
                long fixedFee = tier[1];

                // floor(amount * bps / 10000) + fixed. Integer division rounds down.
                fee = amount * rateBps / 10000 + fixedFee;

                // UPDATE: add this amount only after the fee is calculated.
                volume.put(channel, priorVolume + amount);
            }

            output.add(id + "," + fee);
        }

        return output.toArray(new String[0]);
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

    static final String HEADER = "id,merchant_id,payment_provider,buyer_country,status,amount";

    public static void main(String[] args) {
        check("official example 1", calculateTieredFees(HEADER + "\n"
                + "t1,m1,card,us,payment_completed,6000\n"
                + "t2,m1,card,us,payment_completed,5000\n"
                + "t3,m1,card,us,payment_completed,1000\n"
                + "t4,m1,card,ca,payment_completed,1000",
                new String[][]{{"card", "us", "0", "300", "30"}, {"card", "us", "10000", "200", "20"}, {"card", "ca", "0", "250", "25"}}),
                new String[]{"id,fee", "t1,210", "t2,180", "t3,40", "t4,50"});
        check("official example 2", calculateTieredFees(HEADER + "\n"
                + "a,m1,card,us,payment_completed,10000\n"
                + "b,m1,card,us,payment_completed,1\n"
                + "c,m1,card,us,payment_failed,100000\n"
                + "d,m1,card,us,payment_completed,5000",
                new String[][]{{"card", "us", "0", "100", "10"}, {"card", "us", "10000", "50", "5"}}),
                new String[]{"id,fee", "a,110", "b,5", "c,0", "d,30"});

        // Extra edge cases
        String[][] unordered = {{"card", "us", "20000", "100", "0"}, {"card", "us", "0", "300", "0"}, {"card", "us", "10000", "200", "0"}};
        check("tiers given out of order; prior volume 9999 / 10000 / 20000", calculateTieredFees(HEADER + "\n"
                + "a,m1,card,us,payment_completed,9999\n"
                + "b,m1,card,us,payment_completed,1\n"
                + "c,m1,card,us,payment_completed,10000\n"
                + "d,m1,card,us,payment_completed,10000", unordered),
                new String[]{"id,fee", "a,299", "b,0", "c,200", "d,100"});
        check("different merchant = separate volume", calculateTieredFees(HEADER + "\n"
                + "a,m1,card,us,payment_completed,20000\n"
                + "b,m2,card,us,payment_completed,10000", unordered),
                new String[]{"id,fee", "a,600", "b,300"});
        check("large amounts stay in long", calculateTieredFees(HEADER + "\n"
                + "a,m1,card,us,payment_completed,1000000000\n"
                + "b,m1,card,us,payment_completed,1000000000",
                new String[][]{{"card", "us", "0", "10000", "1000000000"}}),
                new String[]{"id,fee", "a,2000000000", "b,2000000000"});

        System.out.println(passed + " passed, " + failed + " failed");
    }
}
