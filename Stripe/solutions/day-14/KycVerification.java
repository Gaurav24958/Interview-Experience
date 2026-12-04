import java.util.*;

/*
 * Running example used in every comment below (official example 1):
 *
 *   header: business_name,business_profile_name,full_statement_descriptor,short_statement_descriptor,url,product_description
 *   Pawsome Pets Inc.,Pawsome Pets,PAWSOME PETS,Pawsome,pawsome.example,Pet supplies          -> VERIFIED ... | OK
 *   Bean Bliss Coffee Company,Bean Bliss,,Bean,bean.example,Coffee beans                     -> ... | MISSING_FIELD
 *   Global Goods Marketplace Inc.,Global Goods,RETAIL,Global,goods.example,General products  -> ... | GENERIC_DESCRIPTOR
 */
public class KycVerification {

    // Part 3: descriptors that are too generic (compared case-insensitively, whole value)
    private static final Set<String> GENERIC = new HashSet<>(List.of(
            "ONLINE STORE", "ECOMMERCE", "RETAIL", "SHOP", "GENERAL MERCHANDISE"));

    // Part 4: legal / generic words that don't count when comparing names
    private static final Set<String> IGNORED = new HashSet<>(List.of(
            "THE", "INC", "INCORPORATED", "LLC", "LTD", "LIMITED", "CORP", "CORPORATION", "COMPANY", "CO"));

    public String[] validateBusinesses(String csvData) {

        String[] lines = csvData.split("\n", -1);

        // Empty lines at the END are just terminators; an empty line in the middle is a real (bad) row
        int last = lines.length - 1;
        while (last > 0 && lines[last].trim().isEmpty()) {
            last--;
        }

        List<String> result = new ArrayList<>();

        for (int i = 1; i <= last; i++) {                    // i = 0 is the header

            // Input:  "Pawsome Pets Inc.,Pawsome Pets,PAWSOME PETS,Pawsome,pawsome.example,Pet supplies"
            // Output: 6 trimmed fields
            String[] fields = lines[i].split(",", -1);       // -1 keeps empty fields: "a,,b" -> 3 fields
            for (int j = 0; j < fields.length; j++) {
                fields[j] = fields[j].trim();
            }
            String businessName = fields[0];

            String error = firstError(fields);
            if (error == null) {
                result.add("VERIFIED: " + businessName + " | OK");
            } else {
                result.add("NOT VERIFIED: " + businessName + " | " + error);
            }
        }

        return result.toArray(new String[0]);
    }

    // The four checks IN ORDER; the first one that fails is the answer (null = all passed).
    private static String firstError(String[] fields) {

        // Part 1: all six fields present and non-empty
        // Input:  Bean Bliss row, descriptor ""   Output: MISSING_FIELD
        if (fields.length != 6) {
            return "MISSING_FIELD";
        }
        for (String field : fields) {
            if (field.isEmpty()) {
                return "MISSING_FIELD";
            }
        }

        // Part 2: full descriptor length 5..31 (both included)
        // Input:  "PAWSOME PETS" -> 12 characters   Output: fine
        String descriptor = fields[2];
        if (descriptor.length() < 5 || descriptor.length() > 31) {
            return "INVALID_DESCRIPTOR_LENGTH";
        }

        // Part 3: not a generic descriptor (exact match, any case)
        // Input:  "RETAIL"   Output: GENERIC_DESCRIPTOR
        if (GENERIC.contains(descriptor.toUpperCase())) {
            return "GENERIC_DESCRIPTOR";
        }

        // Part 4: business name and profile name must share enough tokens
        // Input:  "Pawsome Pets Inc." -> {PAWSOME, PETS},  "Pawsome Pets" -> {PAWSOME, PETS}
        // Output: 2 shared, smaller set 2 -> 2 * 2 >= 2 -> match
        Set<String> nameTokens = tokens(fields[0]);
        Set<String> profileTokens = tokens(fields[1]);
        if (nameTokens.isEmpty() || profileTokens.isEmpty()) {
            return "NAME_MISMATCH";
        }
        int shared = 0;
        for (String token : nameTokens) {
            if (profileTokens.contains(token)) {
                shared++;
            }
        }
        int smaller = Math.min(nameTokens.size(), profileTokens.size());
        if (shared * 2 < smaller) {                          // "at least half" without decimals
            return "NAME_MISMATCH";
        }

        return null;
    }

    // Input:  "Pawsome Pets Inc."   Output: {PAWSOME, PETS}
    // Why:    upper-case, split on anything that isn't A-Z or 0-9, drop ignored words and duplicates
    private static Set<String> tokens(String name) {
        Set<String> result = new HashSet<>();
        for (String token : name.toUpperCase().split("[^A-Z0-9]+")) {
            if (!token.isEmpty() && !IGNORED.contains(token)) {
                result.add(token);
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
        KycVerification k = new KycVerification();
        String h = "business_name,business_profile_name,full_statement_descriptor,short_statement_descriptor,url,product_description\n";
        check("official 1", k.validateBusinesses(h + "Pawsome Pets Inc.,Pawsome Pets,PAWSOME PETS,Pawsome,pawsome.example,Pet supplies\n"
                + "Bean Bliss Coffee Company,Bean Bliss,,Bean,bean.example,Coffee beans\n"
                + "Global Goods Marketplace Inc.,Global Goods,RETAIL,Global,goods.example,General products"),
                new String[]{"VERIFIED: Pawsome Pets Inc. | OK", "NOT VERIFIED: Bean Bliss Coffee Company | MISSING_FIELD",
                        "NOT VERIFIED: Global Goods Marketplace Inc. | GENERIC_DESCRIPTOR"});
        check("official 2", k.validateBusinesses(h + "Alpha Beta Gamma Delta LLC,Alpha Beta Epsilon Zeta,ALPHA BETA GOODS,Alpha,alpha.example,Analytics\n"
                + "North Star Labs,Totally Different,STAR SERVICES,Star,north.example,Software"),
                new String[]{"VERIFIED: Alpha Beta Gamma Delta LLC | OK", "NOT VERIFIED: North Star Labs | NAME_MISMATCH"});

        // Extra edge cases
        check("descriptor length 4 / 5 / 31 / 32", k.validateBusinesses(h + "A,A,ABCD,s,u,p\nA,A,ABCDE,s,u,p\n"
                + "A,A,ABCDEFGHIJKLMNOPQRSTUVWXYZABCDE,s,u,p\nA,A,ABCDEFGHIJKLMNOPQRSTUVWXYZABCDEF,s,u,p"),
                new String[]{"NOT VERIFIED: A | INVALID_DESCRIPTOR_LENGTH", "VERIFIED: A | OK", "VERIFIED: A | OK",
                        "NOT VERIFIED: A | INVALID_DESCRIPTOR_LENGTH"});
        check("generic check ignores case, needs exact match", k.validateBusinesses(h + "A,A,online store,s,u,p\nA,A,RETAIL SHOP,s,u,p"),
                new String[]{"NOT VERIFIED: A | GENERIC_DESCRIPTOR", "VERIFIED: A | OK"});
        check("whitespace-only field and wrong field count", k.validateBusinesses(h + "A,A,ABCDE,  ,u,p\nA,A,ABCDE,s,u"),
                new String[]{"NOT VERIFIED: A | MISSING_FIELD", "NOT VERIFIED: A | MISSING_FIELD"});
        check("trailing empty lines ignored, interior empty row fails", k.validateBusinesses(h + "A,A,ABCDE,s,u,p\n\nB,B,ABCDE,s,u,p\n\n\n"),
                new String[]{"VERIFIED: A | OK", "NOT VERIFIED:  | MISSING_FIELD", "VERIFIED: B | OK"});
        check("only ignored words -> mismatch", k.validateBusinesses(h + "The Company Inc,The Co,ABCDE,s,u,p"),
                new String[]{"NOT VERIFIED: The Company Inc | NAME_MISMATCH"});
        check("1 of 3 shared is not half", k.validateBusinesses(h + "Red Blue Green,Red Cat Dog,ABCDE,s,u,p"),
                new String[]{"NOT VERIFIED: Red Blue Green | NAME_MISMATCH"});
        check("punctuation splits tokens, duplicates count once", k.validateBusinesses(h + "A.B-C,a b b,ABCDE,s,u,p"),
                new String[]{"VERIFIED: A.B-C | OK"});
        check("first failure wins (length before generic)", k.validateBusinesses(h + "A,Z,SHOP,s,u,p"),
                new String[]{"NOT VERIFIED: A | INVALID_DESCRIPTOR_LENGTH"});
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
