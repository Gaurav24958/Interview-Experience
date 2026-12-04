import java.util.*;

// Day 2 exercise, Level 3: parse a messy gym membership export.
// This is an ORIGINAL teaching scenario. The full spec is in the Level 3 exercise of this day's notebooks.
//
// Fill in parse() and formatLine(), then run:  java GymLogParser.java
// Don't change the records, main() or check(): the tests are your spec.
// Tip: write small helper methods. A 60-line parse() is a sign to split it up.
public class GymLogParser {

    record Member(String id, String name, int visits, String tier) {}

    record ParseResult(List<Member> members, List<String> errors) {}

    static ParseResult parse(String raw) {
        List<Member> members = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        // TODO
        return new ParseResult(members, errors);
    }

    // Format: id left-aligned in 5, a space, name left-aligned in 8, a space,
    // visits right-aligned in 3, a space, tier in UPPERCASE.
    static String formatLine(Member m) {
        // TODO
        return "";
    }

    // ---------------- tests: don't edit below this line ----------------

    static int passed = 0, failed = 0;

    static void check(String name, Object got, Object want) {
        if (Objects.equals(got, want)) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name + "\n   got:  " + got + "\n   want: " + want);
        }
    }

    static Member m(String id, String name, int visits, String tier) {
        return new Member(id, name, visits, tier);
    }

    public static void main(String[] args) {
        // CSV 1: clean, with header
        ParseResult r1 = parse("member_id,name,visits,tier\nm1,Asha,12,gold\nm2,Ben,3,basic");
        check("CSV1 members", r1.members(), List.of(m("m1", "Asha", 12, "gold"), m("m2", "Ben", 3, "basic")));
        check("CSV1 errors", r1.errors(), List.of());

        // CSV 2: extra spaces, upper-case tier, no header
        ParseResult r2 = parse("  m3 ,  Chen  , 7 , GOLD \n m4,Dana,0,platinum");
        check("CSV2 members", r2.members(), List.of(m("m3", "Chen", 7, "gold"), m("m4", "Dana", 0, "platinum")));
        check("CSV2 errors", r2.errors(), List.of());

        // CSV 3: empty fields
        ParseResult r3 = parse("m5,Eve,4,\nm6,,2,gold\n,Finn,1,basic");
        check("CSV3 members", r3.members(), List.of(m("m5", "Eve", 4, "basic")));
        check("CSV3 errors", r3.errors(), List.of("line 2: missing name", "line 3: missing member_id"));

        // CSV 4: wrong column counts
        ParseResult r4 = parse("m7,Gus,5\nm8,Hana,6,gold,extra\nm9,Ivy,8,gold");
        check("CSV4 members", r4.members(), List.of(m("m9", "Ivy", 8, "gold")));
        check("CSV4 errors", r4.errors(),
                List.of("line 1: expected 4 fields, got 3", "line 2: expected 4 fields, got 5"));

        // CSV 5: header, blank lines, bad values
        ParseResult r5 = parse("member_id,name,visits,tier\n\nm10,Jo,ten,gold\nm11,Kai,-2,basic\n"
                + "m12,Lea,9,silver\n\nm13,Max,1,Basic\n");
        check("CSV5 members", r5.members(), List.of(m("m13", "Max", 1, "basic")));
        check("CSV5 errors", r5.errors(), List.of(
                "line 3: invalid visits 'ten'",
                "line 4: negative visits -2",
                "line 5: unknown tier 'silver'"));

        // Edge cases
        ParseResult empty = parse("");
        check("empty input members", empty.members(), List.of());
        check("empty input errors", empty.errors(), List.of());

        ParseResult headerOnly = parse("member_id,name,visits,tier");
        check("header only", headerOnly.members(), List.of());
        check("header only errors", headerOnly.errors(), List.of());

        ParseResult oddHeader = parse("\n  Member_ID , NAME,visits,tier\nm14,Ned,2,gold");
        check("header after blank line, odd case", oddHeader.members(), List.of(m("m14", "Ned", 2, "gold")));
        check("odd header errors", oddHeader.errors(), List.of());

        // formatLine
        check("format gold", formatLine(m("m1", "Asha", 12, "gold")), "m1    Asha      12 GOLD");
        check("format basic", formatLine(m("m13", "Max", 1, "basic")), "m13   Max        1 BASIC");

        System.out.println(passed + " passed, " + failed + " failed");
    }
}
