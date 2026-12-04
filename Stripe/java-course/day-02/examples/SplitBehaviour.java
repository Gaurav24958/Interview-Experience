import java.util.Arrays;
import java.util.regex.Pattern;

// Day 2, Concept 4: split() and its surprises.
// Run:  java SplitBehaviour.java
//
// Expected output:
//   1  "red,green,blue".split(",")       -> [red, green, blue] (3)
//   2  "red,,blue".split(",")            -> [red, , blue] (3)
//   3  "red,green,,".split(",")          -> [red, green] (2)
//   4  "red,green,,".split(",", -1)      -> [red, green, , ] (4)
//   5  ",red".split(",")                 -> [, red] (2)
//   6  "".split(",")                     -> [] (1)
//   7  "a|b|c".split("|")                -> [a, |, b, |, c] (5)
//   8  "a|b|c".split("\\|")              -> [a, b, c] (3)
//   9  "a|b|c".split(Pattern.quote("|")) -> [a, b, c] (3)
//   10 "1.5.2".split(".")                -> [] (0)
//   11 "1.5.2".split("\\.")              -> [1, 5, 2] (3)
//   12 "  one   two ".split("\\s+")      -> [, one, two] (3)
//   13 "  one   two ".strip().split(...) -> [one, two] (2)
public class SplitBehaviour {

    static void show(String label, String[] parts) {
        System.out.println(label + " -> " + Arrays.toString(parts) + " (" + parts.length + ")");
    }

    public static void main(String[] args) {
        show("1  \"red,green,blue\".split(\",\")      ", "red,green,blue".split(","));
        show("2  \"red,,blue\".split(\",\")           ", "red,,blue".split(","));      // middle empty field kept
        show("3  \"red,green,,\".split(\",\")         ", "red,green,,".split(","));    // trailing empties DROPPED
        show("4  \"red,green,,\".split(\",\", -1)     ", "red,green,,".split(",", -1)); // -1 keeps them
        show("5  \",red\".split(\",\")                ", ",red".split(","));           // leading empty kept
        show("6  \"\".split(\",\")                    ", "".split(","));               // ONE empty string, not zero
        show("7  \"a|b|c\".split(\"|\")               ", "a|b|c".split("|"));          // | is special in regex
        show("8  \"a|b|c\".split(\"\\\\|\")             ", "a|b|c".split("\\|"));
        show("9  \"a|b|c\".split(Pattern.quote(\"|\"))", "a|b|c".split(Pattern.quote("|")));
        show("10 \"1.5.2\".split(\".\")               ", "1.5.2".split("."));          // . means "any character"
        show("11 \"1.5.2\".split(\"\\\\.\")             ", "1.5.2".split("\\."));
        show("12 \"  one   two \".split(\"\\\\s+\")     ", "  one   two ".split("\\s+"));
        show("13 \"  one   two \".strip().split(...)", "  one   two ".strip().split("\\s+"));
    }
}
