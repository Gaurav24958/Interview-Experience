import java.util.*;

/*
 * Running example used in every comment below:
 *
 *   rules      = ["BLOCK if (country=\"US\" OR country=\"CA\") AND flagged=true",
 *                 "ACCEPT if trusted=true"]
 *   attributes = ["country=\"CA\"", "flagged=false", "trusted=true"]
 *   answer     = "ACCEPT"
 *
 *   Rule 1 is false (the country matches, but flagged is false), so we move on.
 *   Rule 2 is true, so the answer is ACCEPT.
 */
public class OrderedActionRules {

    public String evaluateOrderedRules(String[] rules, String[] attributes) {

        // ---------- Step 1: attributes -> map ----------
        // Input : ["country=\"CA\"", "flagged=false", "trusted=true"]
        // Output: { country -> "CA,  flagged -> false,  trusted -> true }
        //         (a leading " marks a string value: "CA means the string CA)
        // Why: every comparison needs a field's value, and a map finds it in one step.
        HashMap<String, String> map = new HashMap<>();
        for (int i = 0; i < attributes.length; i++) {
            // Split at the FIRST '=' only. A string value can contain '=' itself,
            // e.g. note="a=b" would break with split("=").
            int eq = attributes[i].indexOf('=');
            String name = attributes[i].substring(0, eq).trim();      // "country"
            String value = tokenize(attributes[i].substring(eq + 1)).get(0);   // "\"CA\"" -> "CA (with marker)
            map.put(name, value);
        }

        // ---------- Step 2: check the rules in order; the first true one wins ----------
        for (int i = 0; i < rules.length; i++) {

            // Input : BLOCK if (country="US" OR country="CA") AND flagged=true
            // Output: [BLOCK] [if] [(] [country] [=] ["US] [OR] [country] [=] ["CA] [)] [AND] [flagged] [=] [true]
            // Why: we can't split on spaces. "Sand and Stone" has spaces but is ONE value,
            //      and amount>=50 has no spaces but is THREE pieces.
            List<String> tokens = tokenize(rules[i]);
            String action = tokens.get(0);            // "BLOCK"   (tokens.get(1) is just "if")

            // ---------- Step 3: every comparison -> "true" / "false" ----------
            // Input : ( country = "US  OR  country = "CA  )  AND  flagged = true
            // Output: ( false          OR  true           )  AND  false
            // Why: a comparison is always 3 pieces (left, operator, right). Once each one
            //      is a plain true/false, only brackets, AND and OR are left to deal with.
            List<String> list = new ArrayList<>();
            int j = 2;                                // start after the action and "if"
            while (j < tokens.size()) {
                String t = tokens.get(j);
                if (t.equals("(") || t.equals(")") || t.equals("AND") || t.equals("OR")) {
                    list.add(t);                      // keep the structure pieces as they are
                    j++;
                } else {
                    // t is the left side of a comparison: e.g.  country  =  "US
                    String left = valueOf(t, map);                    // country -> "CA
                    String op = tokens.get(j + 1);                    // =
                    String right = valueOf(tokens.get(j + 2), map);   // "US stays "US
                    list.add(String.valueOf(compare(left, op, right)));   // "false"
                    j = j + 3;                        // skip all 3 pieces
                }
            }

            // ---------- Step 4: solve brackets, innermost first ----------
            // Input : [(] [false] [OR] [true] [)] [AND] [false]
            // Output: [true] [AND] [false]
            // Why: brackets must be worked out before what's around them. The first ")"
            //      always belongs to an innermost bracket, so its "(" is the closest one
            //      to its left. Solve the inside, then put the answer in place of "( ... )".
            //      Nested example: ((a OR b) AND c)  ->  (x AND c)  ->  y
            while (list.contains(")")) {
                int close = list.indexOf(")");                // first ")"
                int open = close;
                while (!list.get(open).equals("(")) {
                    open--;                                   // walk left to its "("
                }
                boolean inside = solveFlat(list.subList(open + 1, close));   // false OR true -> true
                list.subList(open, close + 1).clear();        // remove ( false OR true )
                list.add(open, String.valueOf(inside));       // put "true" in its place
            }

            // ---------- Step 5: no brackets left -> one true/false ----------
            // Input : [true] [AND] [false]
            // Output: false   -> rule 1 doesn't match, try rule 2
            if (solveFlat(list)) {
                return action;                        // rule 2: [true] -> true -> "ACCEPT"
            }
        }
        return "ACCEPT";                              // no rule matched: the default
    }

    // A list with NO brackets -> one answer.
    //   Input : [true] [AND] [false] [OR] [true]
    //   Output: true
    // Why: AND comes before OR (like x before + in maths). So OR splits the list into groups,
    //      and AND joins the items inside a group:
    //        true AND false  |OR|  true    ->  group 1 = [true, false]  group 2 = [true]
    //      The answer is true if ANY group has ALL items true. Group 2 is all true -> true.
    private static boolean solveFlat(List<String> list) {
        boolean anyGroupTrue = false;     // has any finished group been all true?
        boolean groupAllTrue = true;      // is the group we're reading all true so far?
        for (String t : list) {
            if (t.equals("OR")) {
                anyGroupTrue = anyGroupTrue || groupAllTrue;   // a group just ended
                groupAllTrue = true;                           // start the next group
            } else if (!t.equals("AND")) {
                groupAllTrue = groupAllTrue && t.equals("true");   // one false spoils the group
            }
        }
        return anyGroupTrue || groupAllTrue;                   // don't forget the last group
    }

    // One side of a comparison -> its value.
    //   valueOf("country", map) -> "CA      (a field name: look it up)
    //   valueOf("\"US", map)    -> "US      (already a value: a string)
    //   valueOf("5000", map)    -> 5000     (already a value: a number)
    //   valueOf("true", map)    -> true     (already a value: a boolean)
    // Why: the field can be on EITHER side ("Sand and Stone" == merchant), so we look up
    //      both sides the same way instead of assuming the field is on the left.
    private static String valueOf(String t, HashMap<String, String> map) {
        if (map.containsKey(t)) {
            return map.get(t);
        }
        return t;
    }

    // Two values and an operator -> true/false.
    //   compare("8000", "<=", "5000")    -> false   (numbers, compared by value)
    //   compare("+007", "==", "7")       -> true    (+007 and 7 are the same number)
    //   compare("\"CA", "=", "\"US")     -> false   (strings, exact text)
    //   compare("false", "!=", "true")   -> true    (booleans, exact text)
    // Why: numbers must compare as numbers. As text, "+007" isn't "7", and "9" > "10".
    private static boolean compare(String a, String op, String b) {
        char first = a.charAt(0);
        if (Character.isDigit(first) || first == '-' || first == '+') {
            int c = Long.compare(Long.parseLong(a), Long.parseLong(b));   // -1, 0 or 1
            if (op.equals("<"))  return c < 0;
            if (op.equals("<=")) return c <= 0;
            if (op.equals(">"))  return c > 0;
            if (op.equals(">=")) return c >= 0;
            if (op.equals("!=")) return c != 0;
            return c == 0;                                         // = or ==
        }
        if (op.equals("!=")) return !a.equals(b);
        return a.equals(b);                                        // = or ==
    }

    // Text -> pieces.
    //   tokenize("amount>=50 AND m=\"Sand and Stone\"")
    //     -> [amount] [>=] [50] [AND] [m] [=] ["Sand and Stone]
    // Why: walk one character at a time and decide what each character starts:
    //   space/tab/newline -> skip       ( or )      -> one piece
    //   "                 -> a string, read to the closing quote (so "and" inside stays text)
    //   = ! < >           -> an operator, read all of them (so >= is one piece)
    //   anything else     -> a word or number, read until a space or special character
    private static List<String> tokenize(String s) {
        List<String> tokens = new ArrayList<>();
        int i = 0;
        while (i < s.length()) {
            char c = s.charAt(i);
            if (Character.isWhitespace(c)) {
                i++;
            } else if (c == '(' || c == ')') {
                tokens.add("" + c);
                i++;
            } else if (c == '"') {
                // "Sand and Stone"  ->  "Sand and Stone   (leading " = marker: this is a string)
                // "a \"b\""         ->  "a "b"            (backslash: keep the next character as it is)
                StringBuilder sb = new StringBuilder("\"");
                i++;                                     // skip the opening quote
                while (s.charAt(i) != '"') {
                    if (s.charAt(i) == '\\') {
                        i++;                             // skip the backslash itself
                    }
                    sb.append(s.charAt(i));
                    i++;
                }
                i++;                                     // skip the closing quote
                tokens.add(sb.toString());
            } else if ("=!<>".indexOf(c) >= 0) {
                // >=  ==  !=  <=  =  <  >
                int start = i;
                while (i < s.length() && "=!<>".indexOf(s.charAt(i)) >= 0) {
                    i++;
                }
                tokens.add(s.substring(start, i));
            } else {
                // amount   -5   AND   trusted_partner   (stops at a space or ( ) " = ! < >)
                int start = i;
                while (i < s.length() && !Character.isWhitespace(s.charAt(i))
                        && "()\"=!<>".indexOf(s.charAt(i)) < 0) {
                    i++;
                }
                tokens.add(s.substring(start, i));
            }
        }
        return tokens;
    }

    // ===== Tests (not part of the solution) =====
    static int passed = 0, failed = 0;
    static void check(String name, String got, String want) {
        if (got.equals(want)) { passed++; System.out.println("[PASS] " + name); }
        else { failed++; System.out.println("[FAIL] " + name + "  got " + got + ", want " + want); }
    }
    static String run(String[] r, String[] a) { return new OrderedActionRules().evaluateOrderedRules(r, a); }

    public static void main(String[] args) {
        check("ex1", run(new String[]{"BLOCK if fraud_flag=true","ACCEPT if trusted_partner=true","BLOCK if amount>10000"}, new String[]{"fraud_flag=false","trusted_partner=true","amount=15000"}), "ACCEPT");
        check("ex2", run(new String[]{"BLOCK if amount>100","ACCEPT if trusted_partner=true"}, new String[]{"amount=200","trusted_partner=true"}), "BLOCK");
        check("ex3", run(new String[]{"ACCEPT if trusted_partner=true AND amount<=5000","BLOCK if fraud_flag=true OR amount>=20000"}, new String[]{"trusted_partner=true","amount=8000","fraud_flag=false"}), "ACCEPT");
        check("ex4", run(new String[]{"ACCEPT if \"Sand and Stone\" == merchant","BLOCK if flagged=true"}, new String[]{"merchant=\"Sand and Stone\"","flagged=true"}), "ACCEPT");
        check("ex5", run(new String[]{"BLOCK if (country=\"US\" OR country=\"CA\") AND flagged=true","ACCEPT if trusted=true"}, new String[]{"country=\"CA\"","flagged=false","trusted=true"}), "ACCEPT");
        check("ex6", run(new String[]{"ACCEPT\tif\ttrusted=true","BLOCK\r\nif\r\namount>=50"}, new String[]{"trusted=false","amount=50"}), "BLOCK");
        // extra
        check("no rules -> ACCEPT", run(new String[]{}, new String[]{"a=1"}), "ACCEPT");
        check("AND before OR: a OR b AND c with a=true,b=false,c=false -> true", run(new String[]{"BLOCK if a=true OR b=true AND c=true"}, new String[]{"a=true","b=false","c=false"}), "BLOCK");
        check("brackets change it: (a OR b) AND c -> false", run(new String[]{"BLOCK if (a=true OR b=true) AND c=true"}, new String[]{"a=true","b=false","c=false"}), "ACCEPT");
        check("literal on the left with <: 100 < amount", run(new String[]{"BLOCK if 100 < amount"}, new String[]{"amount=101"}), "BLOCK");
        check("100 < amount false at 100", run(new String[]{"BLOCK if 100 < amount"}, new String[]{"amount=100"}), "ACCEPT");
        check("leading sign and zeros: +007 == 7", run(new String[]{"BLOCK if n == +007"}, new String[]{"n=7"}), "BLOCK");
        check("negative numbers", run(new String[]{"BLOCK if n < -3"}, new String[]{"n=-10"}), "BLOCK");
        check("string with escapes and = inside", run(new String[]{"BLOCK if m == \"a \\\"b\\\" = c\\\\\""}, new String[]{"m=\"a \\\"b\\\" = c\\\\\""}), "BLOCK");
        check("case-sensitive strings", run(new String[]{"BLOCK if c = \"us\""}, new String[]{"c=\"US\""}), "ACCEPT");
        check("!= on strings and bools", run(new String[]{"BLOCK if c != \"US\" AND f != true"}, new String[]{"c=\"CA\"","f=false"}), "BLOCK");
        check("parentheses and OR inside a quoted string", run(new String[]{"BLOCK if m = \"(x OR y)\""}, new String[]{"m=\"(x OR y)\""}), "BLOCK");
        check("nested brackets", run(new String[]{"BLOCK if ((a=1 OR a=2) AND (b=1 OR (b=2 AND c=3)))"}, new String[]{"a=2","b=2","c=3"}), "BLOCK");
        check("empty string value", run(new String[]{"BLOCK if m = \"\""}, new String[]{"m=\"\""}), "BLOCK");
        check("left-to-right OR chain where first is true still parses the rest", run(new String[]{"ACCEPT if a=1 OR b=1 OR c=1", "BLOCK if a=1"}, new String[]{"a=1","b=0","c=0"}), "ACCEPT");
        check("first rule false after an OR chain, second rule checked correctly", run(new String[]{"ACCEPT if a=0 OR b=0 AND c=1", "BLOCK if c=0"}, new String[]{"a=1","b=0","c=0"}), "BLOCK");
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
