import java.util.*;

/*
 * Running example used in every comment below (official example 2):
 *
 *   rule   = NOT (status == "blocked" OR retries > +003)
 *   answer = (NOT (OR (== status "blocked") (> retries 3)))
 *
 * Same idea as Ordered Action Rules, but instead of turning each piece into
 * true/false we turn it into its output text, and we also check the input is valid.
 */
public class BooleanRuleParser {

    private static final String INVALID = "INVALID";

    public static String parseRuleExpression(String rule) {

        // ---------- Step 1: text -> tokens (null means a lexical error) ----------
        // Input : NOT (status == "blocked" OR retries > +003)
        // Output: [NOT] [(] [status] [==] ["blocked"] [OR] [retries] [>] [3] [)]
        // Why: we need whole pieces to work with. The tokenizer also fixes numbers to their
        //      final form (+003 -> 3) and rejects bad characters straight away.
        List<String> tokens = tokenize(rule);
        if (tokens == null || tokens.size() > 200000) {
            return INVALID;
        }

        // ---------- Step 2: one left-to-right pass with a STACK of lists ----------
        // Each "(" starts a new list on top of the stack; each ")" finishes the top list,
        // turns it into ONE piece of output text, and adds that to the list below it.
        //
        //   token        stack (top list on the right)
        //   NOT          [NOT]
        //   (            [NOT] | []
        //   status==...  [NOT] | [(== status "blocked")]
        //   OR           [NOT] | [(== status "blocked"), OR]
        //   retries>3    [NOT] | [(== status "blocked"), OR, (> retries 3)]
        //   )            [NOT, (OR (== status "blocked") (> retries 3))]
        //   end          build the last list -> (NOT (OR (== status "blocked") (> retries 3)))
        //
        // Why a stack: brackets nest, and the most recent "(" is always the one a ")" closes.
        //      Each bracket is finished exactly once, so even 200,000 tokens is fast.
        ArrayDeque<List<String>> stack = new ArrayDeque<>();
        stack.push(new ArrayList<>());

        int i = 0;
        while (i < tokens.size()) {
            String tok = tokens.get(i);

            if (tok.equals("(")) {
                stack.push(new ArrayList<>());
                if (stack.size() - 1 > 1000) {
                    return INVALID;                          // nesting deeper than allowed
                }
                i++;
            } else if (tok.equals(")")) {
                if (stack.size() == 1) {
                    return INVALID;                          // a ")" with no "(" before it
                }
                String inside = build(stack.pop());          // "( ... )" -> one piece of text
                if (inside == null) {
                    return INVALID;                          // e.g. "()" or "(a == 1 AND)"
                }
                stack.peek().add(inside);
                i++;
            } else if (tok.equals("NOT") || tok.equals("AND") || tok.equals("OR")) {
                stack.peek().add(tok);
                i++;
            } else if (isIdentifier(tok)) {
                // A comparison must be exactly: identifier  operator  literal
                // Input : [retries] [>] [3]     Output: (> retries 3)
                if (i + 2 >= tokens.size()
                        || !isOperator(tokens.get(i + 1))
                        || !isLiteral(tokens.get(i + 2))) {
                    return INVALID;                          // e.g. "age >= AND ..."
                }
                stack.peek().add("(" + tokens.get(i + 1) + " " + tok + " " + tokens.get(i + 2) + ")");
                i = i + 3;
            } else {
                return INVALID;                              // an operator or literal in the wrong place
            }
        }

        if (stack.size() != 1) {
            return INVALID;                                  // a "(" that was never closed
        }
        String result = build(stack.pop());
        if (result == null) {
            return INVALID;
        }
        return result;
    }

    // One bracket level (no brackets inside any more) -> one piece of output text, or null if invalid.
    //   Input : [(== a 1), OR, (== b 2), AND, NOT, (== c 3)]
    //   Output: (OR (== a 1) (AND (== b 2) (NOT (== c 3))))
    // Why: priority is NOT first, then AND, then OR, so we apply them in that order.
    //      A valid list always looks like:  NOT* piece  ( AND|OR  NOT* piece )*
    private static String build(List<String> list) {
        List<String> pieces = new ArrayList<>();     // the operands, with their NOTs applied
        List<String> ops = new ArrayList<>();        // the AND/OR between them

        int i = 0;
        while (true) {
            // NOTs: count them, e.g. NOT NOT x
            int nots = 0;
            while (i < list.size() && list.get(i).equals("NOT")) {
                nots++;
                i++;
            }
            // then there MUST be a piece (not a keyword, not the end)
            if (i >= list.size() || isKeyword(list.get(i))) {
                return null;                         // empty "()", "a == 1 AND", "NOT" on its own
            }
            String piece = list.get(i);
            i++;
            // NOT groups to the right: NOT NOT x -> (NOT (NOT x))
            for (int k = 0; k < nots; k++) {
                piece = "(NOT " + piece + ")";
            }
            pieces.add(piece);

            if (i == list.size()) {
                break;                               // finished cleanly
            }
            // between two pieces there MUST be AND or OR
            String op = list.get(i);
            if (!op.equals("AND") && !op.equals("OR")) {
                return null;                         // two pieces in a row
            }
            ops.add(op);
            i++;
        }

        // AND before OR. Like Ordered Action Rules: OR splits the pieces into groups,
        // and AND joins the pieces inside a group, left to right.
        //   pieces [A, B, C]  ops [OR, AND]  ->  groups: [A]  [(AND B C)]
        List<String> groups = new ArrayList<>();
        String current = pieces.get(0);
        for (int k = 0; k < ops.size(); k++) {
            if (ops.get(k).equals("AND")) {
                current = "(AND " + current + " " + pieces.get(k + 1) + ")";
            } else {                                 // OR: this group is finished
                groups.add(current);
                current = pieces.get(k + 1);
            }
        }
        groups.add(current);

        // Then OR the groups together, left to right:  [A] [X] -> (OR A X)
        String result = groups.get(0);
        for (int k = 1; k < groups.size(); k++) {
            result = "(OR " + result + " " + groups.get(k) + ")";
        }
        return result;
    }

    // ===================== Tokenizer =====================
    // Text -> tokens, or null if the text has a lexical error.
    //   tokenize("NOT (status == \"blocked\" OR retries > +003)")
    //     -> [NOT] [(] [status] [==] ["blocked"] [OR] [retries] [>] [3] [)]
    private static List<String> tokenize(String s) {
        List<String> tokens = new ArrayList<>();
        int i = 0;
        while (i < s.length()) {
            char c = s.charAt(i);

            if (c == ' ' || c == '\t' || c == '\r' || c == '\n') {
                i++;                                         // the only allowed whitespace

            } else if (c == '(' || c == ')') {
                tokens.add("" + c);
                i++;

            } else if (c == '"') {
                // A string: "blocked" -> "blocked" (kept with its quotes, as the output needs)
                // Only \" and \\ are allowed escapes, every character must be printable,
                // and the string must be closed.
                int start = i;
                int decodedLength = 0;
                i++;
                while (true) {
                    if (i >= s.length()) {
                        return null;                         // no closing quote
                    }
                    char ch = s.charAt(i);
                    if (ch == '"') {
                        break;                               // the closing quote
                    }
                    if (ch < 32 || ch > 126) {
                        return null;                         // not printable ASCII
                    }
                    if (ch == '\\') {
                        if (i + 1 >= s.length() || (s.charAt(i + 1) != '"' && s.charAt(i + 1) != '\\')) {
                            return null;                     // an escape other than \" or \\
                        }
                        i++;                                 // the escaped character counts as one
                    }
                    decodedLength++;
                    i++;
                }
                if (decodedLength > 100) {
                    return null;
                }
                i++;                                         // past the closing quote
                tokens.add(s.substring(start, i));           // the original text is already canonical

            } else if (c == '=' || c == '!' || c == '<' || c == '>') {
                // == != < <= > >=   (a single = or ! is not allowed)
                boolean nextIsEquals = i + 1 < s.length() && s.charAt(i + 1) == '=';
                if (nextIsEquals) {
                    tokens.add("" + c + "=");
                    i = i + 2;
                } else if (c == '<' || c == '>') {
                    tokens.add("" + c);
                    i++;
                } else {
                    return null;
                }

            } else if (isDigit(c) || c == '+' || c == '-') {
                // An integer: optional sign, then one or more digits. Store it in final form:
                //   +003 -> 3     -0 -> 0     -0042 -> -42     000 -> 0
                boolean negative = (c == '-');
                if (c == '+' || c == '-') {
                    i++;
                }
                int start = i;
                while (i < s.length() && isDigit(s.charAt(i))) {
                    i++;
                }
                if (i == start) {
                    return null;                             // a sign with no digits after it
                }
                String digits = s.substring(start, i);
                int firstNonZero = 0;
                while (firstNonZero < digits.length() - 1 && digits.charAt(firstNonZero) == '0') {
                    firstNonZero++;                          // drop leading zeros, keep at least one digit
                }
                digits = digits.substring(firstNonZero);
                if (negative && !digits.equals("0")) {
                    tokens.add("-" + digits);
                } else {
                    tokens.add(digits);                      // includes -0 -> 0
                }

            } else if (isLetter(c) || c == '_') {
                // An identifier or a keyword: letters, digits, underscores
                int start = i;
                while (i < s.length() && (isLetter(s.charAt(i)) || isDigit(s.charAt(i)) || s.charAt(i) == '_')) {
                    i++;
                }
                String word = s.substring(start, i);
                if (word.length() > 100) {
                    return null;
                }
                tokens.add(word);

            } else {
                return null;                                 // any other character
            }
        }
        return tokens;
    }

    // ===================== Small helpers: what kind of token is this? =====================

    private static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    private static boolean isLetter(char c) {                // ASCII letters only
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
    }

    private static boolean isKeyword(String t) {
        return t.equals("NOT") || t.equals("AND") || t.equals("OR");
    }

    private static boolean isIdentifier(String t) {          // status, retries, _x1 (but not NOT/AND/OR)
        char c = t.charAt(0);
        return (isLetter(c) || c == '_') && !isKeyword(t);
    }

    private static boolean isOperator(String t) {
        return t.equals("==") || t.equals("!=") || t.equals("<") || t.equals("<=")
                || t.equals(">") || t.equals(">=");
    }

    private static boolean isLiteral(String t) {             // "text"  or  3  or  -42
        char c = t.charAt(0);
        return c == '"' || isDigit(c) || c == '-';
    }

    // ===== Tests (not part of the solution) =====
    static int passed = 0, failed = 0;
    static void check(String name, String got, String want) {
        if (got.equals(want)) { passed++; System.out.println("[PASS] " + name); }
        else { failed++; System.out.println("[FAIL] " + name + "\n   got:  " + got + "\n   want: " + want); }
    }

    public static void main(String[] args) {
        check("ex1", parseRuleExpression("age >= 18 AND country == \"US\""), "(AND (>= age 18) (== country \"US\"))");
        check("ex2", parseRuleExpression("NOT (status == \"blocked\" OR retries > +003)"), "(NOT (OR (== status \"blocked\") (> retries 3)))");
        check("ex3", parseRuleExpression("age >= AND active == 1"), "INVALID");
        // precedence and associativity
        check("AND before OR", parseRuleExpression("a == 1 OR b == 2 AND c == 3"), "(OR (== a 1) (AND (== b 2) (== c 3)))");
        check("AND left-assoc", parseRuleExpression("a == 1 AND b == 2 AND c == 3"), "(AND (AND (== a 1) (== b 2)) (== c 3))");
        check("OR left-assoc", parseRuleExpression("a == 1 OR b == 2 OR c == 3"), "(OR (OR (== a 1) (== b 2)) (== c 3))");
        check("NOT binds tighter than AND", parseRuleExpression("NOT a == 1 AND b == 2"), "(AND (NOT (== a 1)) (== b 2))");
        check("NOT NOT", parseRuleExpression("NOT NOT a == 1"), "(NOT (NOT (== a 1)))");
        check("brackets override", parseRuleExpression("(a == 1 OR b == 2) AND c == 3"), "(AND (OR (== a 1) (== b 2)) (== c 3))");
        check("nested brackets", parseRuleExpression("((a == 1))"), "(== a 1)");
        check("NOT before a bracket inside AND", parseRuleExpression("x != 0 AND NOT (y < -5)"), "(AND (!= x 0) (NOT (< y -5)))");
        // numbers
        check("-0 -> 0", parseRuleExpression("a == -0"), "(== a 0)");
        check("-0042 -> -42", parseRuleExpression("a <= -0042"), "(<= a -42)");
        check("000 -> 0", parseRuleExpression("a > 000"), "(> a 0)");
        // strings
        check("escapes kept", parseRuleExpression("m == \"a \\\"q\\\" \\\\ b\""), "(== m \"a \\\"q\\\" \\\\ b\")");
        check("keywords inside a string", parseRuleExpression("m == \"NOT (AND) OR\""), "(== m \"NOT (AND) OR\")");
        check("empty string ok", parseRuleExpression("m == \"\""), "(== m \"\")");
        check("bad escape", parseRuleExpression("m == \"a\\nb\""), "INVALID");
        check("unclosed string", parseRuleExpression("m == \"abc"), "INVALID");
        // whitespace
        check("tabs and newlines", parseRuleExpression("\ta\r\n==\n1\t"), "(== a 1)");
        // invalid shapes
        check("empty input", parseRuleExpression(""), "INVALID");
        check("only spaces", parseRuleExpression("   "), "INVALID");
        check("empty brackets", parseRuleExpression("()"), "INVALID");
        check("unclosed (", parseRuleExpression("(a == 1"), "INVALID");
        check("extra )", parseRuleExpression("a == 1)"), "INVALID");
        check("dangling AND", parseRuleExpression("a == 1 AND"), "INVALID");
        check("NOT alone", parseRuleExpression("NOT"), "INVALID");
        check("two comparisons in a row", parseRuleExpression("a == 1 b == 2"), "INVALID");
        check("literal on the left", parseRuleExpression("1 == a"), "INVALID");
        check("identifier as literal", parseRuleExpression("a == b"), "INVALID");
        check("single =", parseRuleExpression("a = 1"), "INVALID");
        check("lower-case and is an identifier", parseRuleExpression("a == 1 and b == 2"), "INVALID");
        check("sign without digits", parseRuleExpression("a == +"), "INVALID");
        check("bad character", parseRuleExpression("a == 1 & b == 2"), "INVALID");
        check("keyword as identifier", parseRuleExpression("NOT == 1"), "INVALID");
        check("OR at the start", parseRuleExpression("OR a == 1"), "INVALID");
        StringBuilder deep = new StringBuilder();
        for (int k = 0; k < 1001; k++) deep.append('(');
        deep.append("a == 1");
        for (int k = 0; k < 1001; k++) deep.append(')');
        check("nesting 1001 -> INVALID", parseRuleExpression(deep.toString()), "INVALID");
        StringBuilder ok = new StringBuilder();
        for (int k = 0; k < 1000; k++) ok.append('(');
        ok.append("a == 1");
        for (int k = 0; k < 1000; k++) ok.append(')');
        StringBuilder tooMany = new StringBuilder("(a == 1)");
        for (int k = 0; k < 40000; k++) tooMany.append(" OR (a == 1)");   // about 240,000 tokens
        check("over 200,000 tokens -> INVALID", parseRuleExpression(tooMany.toString()), "INVALID");
        check("nesting 1000 -> fine", parseRuleExpression(ok.toString()), "(== a 1)");
        StringBuilder big = new StringBuilder("(a == 1)");
        for (int k = 0; k < 30000; k++) big.append(" OR (a == 1)");   // about 180,000 tokens (limit 200,000)
        long t0 = System.currentTimeMillis();
        String r = parseRuleExpression(big.toString());
        check("30,001 bracket groups parse quickly (" + (System.currentTimeMillis() - t0) + " ms)", r.startsWith("(OR (OR") ? "ok" : r, "ok");
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
