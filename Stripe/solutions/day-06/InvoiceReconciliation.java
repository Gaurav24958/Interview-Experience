import java.util.*;

public class InvoiceReconciliation {

    public static String reconcilePayment(String payment, String[] invoices, int forgiveness) {
        // ---------- Step 1: parse the payment ----------
        // Split on ", ". The memo may itself contain ", ", so everything from piece 2 onward
        // is glued back together with ", " to rebuild the original memo.
        String[] pieces = payment.split(", ");
        String paymentId = pieces[0].trim();
        long amount = Long.parseLong(pieces[1].trim());

        String memo = "";
        for (int i = 2; i < pieces.length; i++) {
            if (i > 2) {
                memo = memo + ", ";              // put back the separator split() removed
            }
            memo = memo + pieces[i];
        }

        // ---------- Step 2: parse the invoices ----------
        // Each invoice stays a String[] {id, dueDate, amount}, trimmed once here.
        List<String[]> openInvoices = new ArrayList<>();
        for (String text : invoices) {
            String[] f = text.split(",");        // invoice fields never contain commas
            openInvoices.add(new String[]{f[0].trim(), f[1].trim(), f[2].trim()});
        }

        // ---------- Step 3: tier 1, ID match ----------
        String referencedId = findReferencedId(memo);
        if (referencedId != null) {
            List<String[]> candidates = new ArrayList<>();
            for (String[] invoice : openInvoices) {
                if (invoice[0].equals(referencedId)) {
                    candidates.add(invoice);     // matches even if the amount is different
                }
            }
            if (!candidates.isEmpty()) {
                return matched(paymentId, amount, earliestDue(candidates));
            }
        }

        // ---------- Step 4: tier 2, exact amount ----------
        List<String[]> exact = new ArrayList<>();
        for (String[] invoice : openInvoices) {
            if (Long.parseLong(invoice[2]) == amount) {
                exact.add(invoice);
            }
        }
        if (!exact.isEmpty()) {
            return matched(paymentId, amount, earliestDue(exact));
        }

        // ---------- Step 5: tier 3, fuzzy amount (only when forgiveness > 0) ----------
        if (forgiveness > 0) {
            List<String[]> close = new ArrayList<>();
            for (String[] invoice : openInvoices) {
                long difference = Math.abs(Long.parseLong(invoice[2]) - amount);
                // difference == 0 belongs to the exact tier (already checked above).
                // "<=" because a difference exactly equal to forgiveness still counts.
                if (difference != 0 && difference <= forgiveness) {
                    close.add(invoice);
                }
            }
            if (!close.isEmpty()) {
                return matched(paymentId, amount, earliestDue(close));
            }
        }

        // ---------- Step 6: nothing matched ----------
        return "Payment " + paymentId + " could not be matched to any invoice";
    }

    // Looks for "paying for:" or "paying off:" in any letter case.
    // Returns the text after the marker, trimmed and in its ORIGINAL case, or null if there is no marker.
    private static String findReferencedId(String memo) {
        // Search a lower-case COPY so "Paying For:" is found too...
        String lower = memo.toLowerCase();
        String[] markers = {"paying for:", "paying off:"};
        for (String marker : markers) {
            int position = lower.indexOf(marker);
            if (position != -1) {
                // ...but cut the id out of the ORIGINAL memo, so "INV-7" keeps its capitals.
                // Lower-casing doesn't change positions, so the same index works on both.
                String id = memo.substring(position + marker.length()).trim();
                if (!id.isEmpty()) {
                    return id;
                }
            }
        }
        return null;
    }

    // Earliest due date wins. "YYYY-MM-DD" strings sort the same way the dates do,
    // so compareTo on the text is enough. A tie on the date keeps the earlier invoice in the list.
    private static String[] earliestDue(List<String[]> candidates) {
        String[] best = candidates.get(0);
        for (int i = 1; i < candidates.size(); i++) {
            String[] next = candidates.get(i);
            if (next[1].compareTo(best[1]) < 0) {
                best = next;
            }
        }
        return best;
    }

    private static String matched(String paymentId, long amount, String[] invoice) {
        return "Payment " + paymentId + " paid " + amount + " for invoice " + invoice[0]
                + " due on " + invoice[1];
    }

    // ===== Tests (not part of the solution) =====
    static int passed = 0, failed = 0;

    static void check(String name, String got, String want) {
        if (got.equals(want)) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name + "\n   got:  " + got + "\n   want: " + want);
        }
    }

    public static void main(String[] args) {
        check("official example 1 (ID beats amount)", reconcilePayment("pay_1, 100, paying for: INV-7",
                new String[]{"INV-7, 2026-03-01, 250", "INV-3, 2026-02-01, 100"}, 0),
                "Payment pay_1 paid 100 for invoice INV-7 due on 2026-03-01");
        check("official example 2 (exact, earliest due, comma in memo)", reconcilePayment("pay_2, 100, March rent, thanks",
                new String[]{"INV-9, 2026-04-01, 100", "INV-4, 2026-01-15, 100"}, 0),
                "Payment pay_2 paid 100 for invoice INV-4 due on 2026-01-15");
        check("official example 3 (fuzzy, inclusive edge)", reconcilePayment("pay_3, 98, bank transfer",
                new String[]{"INV-1, 2026-05-01, 100", "INV-2, 2026-06-01, 130"}, 2),
                "Payment pay_3 paid 98 for invoice INV-1 due on 2026-05-01");
        check("official example 4 (no match)", reconcilePayment("pay_4, 500, no matching invoice here",
                new String[]{"INV-1, 2026-05-01, 100", "INV-2, 2026-06-01, 130"}, 0),
                "Payment pay_4 could not be matched to any invoice");

        // Extra edge cases
        check("marker in mixed case, id keeps its case", reconcilePayment("p, 5, Thanks! PAYING OFF:   inv-A ",
                new String[]{"inv-A, 2026-01-01, 999"}, 0), "Payment p paid 5 for invoice inv-A due on 2026-01-01");
        check("marker names an unknown invoice -> fall through to exact", reconcilePayment("p, 100, paying for: NOPE",
                new String[]{"X, 2026-02-01, 100"}, 0), "Payment p paid 100 for invoice X due on 2026-02-01");
        check("exact beats fuzzy even if the fuzzy one is due earlier", reconcilePayment("p, 100, hi",
                new String[]{"F, 2026-01-01, 101", "E, 2026-12-01, 100"}, 5), "Payment p paid 100 for invoice E due on 2026-12-01");
        check("fuzzy: earliest due among several close invoices", reconcilePayment("p, 100, hi",
                new String[]{"A, 2026-03-01, 103", "B, 2026-02-01, 97", "C, 2026-01-01, 110"}, 3),
                "Payment p paid 100 for invoice B due on 2026-02-01");
        check("forgiveness 0 never fuzzy-matches", reconcilePayment("p, 100, hi",
                new String[]{"A, 2026-03-01, 101"}, 0), "Payment p could not be matched to any invoice");
        check("difference one above forgiveness doesn't match", reconcilePayment("p, 100, hi",
                new String[]{"A, 2026-03-01, 103"}, 2), "Payment p could not be matched to any invoice");
        check("payment with no memo at all", reconcilePayment("p, 100",
                new String[]{"A, 2026-03-01, 100"}, 0), "Payment p paid 100 for invoice A due on 2026-03-01");
        check("memo with two commas is rebuilt", reconcilePayment("p, 1, a, b, paying for: Z",
                new String[]{"Z, 2026-03-01, 7"}, 0), "Payment p paid 1 for invoice Z due on 2026-03-01");

        System.out.println(passed + " passed, " + failed + " failed");
    }
}
