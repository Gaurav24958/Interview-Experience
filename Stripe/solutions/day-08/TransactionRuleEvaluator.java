import java.math.BigInteger;
import java.util.*;

/*
 * Running example used in every comment below (official example 4):
 *
 *   transactions = [["p","20","US","true"], ["q","200","CA","false"]]
 *   rules        = ["country == US OR amount > 100 AND cardPresent == false"]
 *   answer       = ["p|ACCEPT", "q|DENY"]
 *
 *   AND and OR have EQUAL priority here, so we simply go left to right:
 *     p:  (true  OR false) AND false  ->  true  AND false  ->  false  -> ACCEPT
 *     q:  (false OR true ) AND true   ->  true  AND true   ->  true   -> DENY
 */
public class TransactionRuleEvaluator {

    public static String[] evaluateTransactions(String[][] transactions, String[] rules) {

        // ---------- Step 1: split every rule into tokens ONCE ----------
        // Input : "country == US OR amount > 100 AND cardPresent == false"
        // Output: [country] [==] [US] [OR] [amount] [>] [100] [AND] [cardPresent] [==] [false]
        // Why: every token is separated by whitespace (brackets too), so split("\\s+") is enough.
        //      We do it once, not once per transaction, because the same rules are reused.
        List<String[]> ruleTokens = new ArrayList<>();
        for (String rule : rules) {
            ruleTokens.add(rule.trim().split("\\s+"));
        }

        // ---------- Step 2: each transaction -> DENY if ANY rule is true ----------
        // Input : ["q","200","CA","false"]
        // Output: "q|DENY"
        String[] output = new String[transactions.length];
        for (int t = 0; t < transactions.length; t++) {
            String[] txn = transactions[t];
            boolean deny = false;
            for (String[] tokens : ruleTokens) {
                if (ruleIsTrue(tokens, txn)) {
                    deny = true;
                    break;                          // one true rule is enough
                }
            }
            if (deny) {
                output[t] = txn[0] + "|DENY";
            } else {
                output[t] = txn[0] + "|ACCEPT";
            }
        }
        return output;
    }

    // One rule + one transaction -> true/false.
    private static boolean ruleIsTrue(String[] tokens, String[] txn) {

        // ---------- Step 3: every comparison -> "true" / "false" ----------
        // Input (for q): [country] [==] [US] [OR] [amount] [>] [100] [AND] [cardPresent] [==] [false]
        // Output       : [false] [OR] [true] [AND] [true]
        // Why: a comparison is always 3 tokens (field, operator, value). After this,
        //      only brackets, AND and OR are left. We jump 3 tokens at a time, so a value
        //      that happens to be spelled "AND" or "OR" is never mistaken for an operator.
        List<String> list = new ArrayList<>();
        int i = 0;
        while (i < tokens.length) {
            String tok = tokens[i];
            if (tok.equals("(") || tok.equals(")") || tok.equals("AND") || tok.equals("OR")) {
                list.add(tok);
                i++;
            } else {
                boolean result = compare(txn, tok, tokens[i + 1], tokens[i + 2]);
                list.add(String.valueOf(result));
                i = i + 3;
            }
        }

        // ---------- Step 4: solve brackets, innermost first ----------
        // Input : [(] [true] [OR] [false] [)] [AND] [false]
        // Output: [true] [AND] [false]
        // Why: the first ")" always closes an innermost bracket, so its "(" is the nearest
        //      one to its left. Solve the inside and put the answer in its place.
        while (list.contains(")")) {
            int close = list.indexOf(")");
            int open = close;
            while (!list.get(open).equals("(")) {
                open--;
            }
            boolean inside = solveLeftToRight(list.subList(open + 1, close));
            list.subList(open, close + 1).clear();
            list.add(open, String.valueOf(inside));
        }

        // ---------- Step 5: no brackets left -> left to right ----------
        return solveLeftToRight(list);
    }

    // A list with NO brackets, read strictly left to right (AND and OR are equal here).
    //   Input : [false] [OR] [true] [AND] [true]
    //   Output: (false OR true) -> true,  then (true AND true) -> true
    // Why: the question says AND and OR have the same priority and fold left to right,
    //      like a calculator that does + and - in the order they appear.
    private static boolean solveLeftToRight(List<String> list) {
        boolean result = list.get(0).equals("true");
        for (int k = 1; k < list.size(); k = k + 2) {
            String op = list.get(k);                          // AND or OR
            boolean next = list.get(k + 1).equals("true");
            if (op.equals("AND")) {
                result = result && next;
            } else {
                result = result || next;
            }
        }
        return result;
    }

    // field operator value -> true/false, for this transaction.
    //   compare(q, "amount", ">", "100")         -> 200 > 100     -> true
    //   compare(q, "country", "==", "US")        -> "CA" == "US"  -> false
    //   compare(q, "cardPresent", "==", "false") -> "false"=="false" -> true
    private static boolean compare(String[] txn, String field, String op, String value) {
        if (field.equals("amount")) {
            // Amounts can have up to 100 digits, far more than a long (about 19 digits).
            // BigInteger holds any size, and it reads "+5", "-5" and "007" correctly.
            int c = new BigInteger(txn[1]).compareTo(new BigInteger(value));   // -1, 0 or 1
            if (op.equals("<"))  return c < 0;
            if (op.equals("<=")) return c <= 0;
            if (op.equals(">"))  return c > 0;
            if (op.equals(">=")) return c >= 0;
            if (op.equals("!=")) return c != 0;
            return c == 0;                                    // ==
        }

        // The other fields are text: exact, case-sensitive match.
        String actual;
        if (field.equals("country")) {
            actual = txn[2];
        } else if (field.equals("cardPresent")) {
            actual = txn[3];
        } else if (field.equals("cardName")) {
            actual = txn[4];
        } else {                                              // merchantName
            actual = txn[5];
        }
        if (op.equals("!=")) {
            return !actual.equals(value);
        }
        return actual.equals(value);                          // ==
    }

    // ===== Tests (not part of the solution) =====
    static int passed = 0, failed = 0;
    static void check(String name, String[] got, String[] want) {
        if (Arrays.equals(got, want)) { passed++; System.out.println("[PASS] " + name); }
        else { failed++; System.out.println("[FAIL] " + name + "\n   got:  " + Arrays.toString(got) + "\n   want: " + Arrays.toString(want)); }
    }

    public static void main(String[] args) {
        check("ex1", evaluateTransactions(new String[][]{{"t1","150","US","false"},{"t2","40","CA","true"},{"t3","70","US","true"}},
                new String[]{"amount > 100 AND country == US","cardPresent == false AND amount >= 50"}), new String[]{"t1|DENY","t2|ACCEPT","t3|ACCEPT"});
        check("ex2", evaluateTransactions(new String[][]{{"a","20","US","false"},{"b","20","CA","false"}},
                new String[]{"( country == US OR country == MX ) AND cardPresent == false"}), new String[]{"a|DENY","b|ACCEPT"});
        check("ex3", evaluateTransactions(new String[][]{{"c1","30","US","true","Visa","Cafe"},{"c2","30","US","true","Amex","Cafe"},{"c3","30","US","true","Visa","Market"}},
                new String[]{"cardName == Visa AND merchantName == Cafe"}), new String[]{"c1|DENY","c2|ACCEPT","c3|ACCEPT"});
        check("ex4 (equal precedence)", evaluateTransactions(new String[][]{{"p","20","US","true"},{"q","200","CA","false"}},
                new String[]{"country == US OR amount > 100 AND cardPresent == false"}), new String[]{"p|ACCEPT","q|DENY"});
        check("100-digit amount vs literal", evaluateTransactions(new String[][]{{"x","1" + "0".repeat(99),"US","true"}},
                new String[]{"amount > " + "9".repeat(99)}), new String[]{"x|DENY"});
        check("signed literal and leading zeros", evaluateTransactions(new String[][]{{"x","007","US","true"}},
                new String[]{"amount == +7 AND amount > -1"}), new String[]{"x|DENY"});
        check("tabs, newlines, form feed, vertical tab", evaluateTransactions(new String[][]{{"x","5","US","true"}},
                new String[]{"\t(\r\ncountry\f==\u000BUS\n)\t"}), new String[]{"x|DENY"});
        check("nested brackets", evaluateTransactions(new String[][]{{"x","5","US","true"}},
                new String[]{"( ( country == CA OR amount < 10 ) AND ( cardPresent == true ) )"}), new String[]{"x|DENY"});
        check("brackets beat left-to-right", evaluateTransactions(new String[][]{{"p","20","US","true"}},
                new String[]{"country == US OR ( amount > 100 AND cardPresent == false )"}), new String[]{"p|DENY"});
        check("value spelled AND is just a value", evaluateTransactions(new String[][]{{"x","5","US","true","AND","OR"}},
                new String[]{"cardName == AND AND merchantName == OR"}), new String[]{"x|DENY"});
        check("!= on text, case-sensitive", evaluateTransactions(new String[][]{{"x","5","us","true"}},
                new String[]{"country != US"}), new String[]{"x|DENY"});
        check("mixed 4- and 6-field rows", evaluateTransactions(new String[][]{{"a","5","US","true"},{"b","5","US","true","Visa","Cafe"}},
                new String[]{"amount <= 5"}), new String[]{"a|DENY","b|DENY"});
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
