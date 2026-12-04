import java.util.*;
import java.util.stream.*;

// Day 3 practice, Level 3: library loans report (ORIGINAL teaching scenario).
// Full spec: the last section of notebooks/05_Streams_and_Final_Exercise.ipynb
// Fill in the four methods, then run:  java LibraryLoans.java   (from this folder)
// Tip: get parseLoans passing first; then reuse daysByMember and booksByMember inside report.
public class LibraryLoans {

    record Loan(String member, String book, int days) {}

    static List<Loan> parseLoans(String raw) {
        List<Loan> loans = new ArrayList<>();
        // TODO
        return loans;
    }

    static TreeMap<String, Integer> daysByMember(List<Loan> loans) {
        TreeMap<String, Integer> result = new TreeMap<>();
        // TODO
        return result;
    }

    static LinkedHashMap<String, List<String>> booksByMember(List<Loan> loans) {
        LinkedHashMap<String, List<String>> result = new LinkedHashMap<>();
        // TODO
        return result;
    }

    static List<String> report(List<Loan> loans) {
        List<String> lines = new ArrayList<>();
        // TODO
        return lines;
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

    public static void main(String[] args) {
        String log1 = "member,book,days\nasha,Dune,14\nben,Emma,7\n asha , dune , 3 \nchen,Ulysses,21\nben,Dracula,14\n";
        List<Loan> loans1 = parseLoans(log1);
        check("L3 parse clean", loans1, List.of(new Loan("asha", "dune", 14), new Loan("ben", "emma", 7), new Loan("asha", "dune", 3),
            new Loan("chen", "ulysses", 21), new Loan("ben", "dracula", 14)));
        check("L3 parse messy", parseLoans("MEMBER,Book,DAYS\n\nzoe,,4\nyan,Odyssey\nxi,Beloved,0\nwes,Rebecca,two\nvi,Hamlet,5,extra\numa,Persuasion,9"),
            List.of(new Loan("uma", "persuasion", 9)));
        check("L3 parse empty", parseLoans(""), List.of());

        check("L3 days by member", daysByMember(loans1), new TreeMap<>(Map.of("asha", 17, "ben", 21, "chen", 21)));
        check("L3 days sorted keys", new ArrayList<>(daysByMember(loans1).keySet()), List.of("asha", "ben", "chen"));

        LinkedHashMap<String, List<String>> bbm = booksByMember(loans1);
        check("L3 books distinct", bbm.get("asha"), List.of("dune"));
        check("L3 books order", bbm.get("ben"), List.of("emma", "dracula"));
        check("L3 member order", new ArrayList<>(bbm.keySet()), List.of("asha", "ben", "chen"));

        check("L3 report", report(loans1), List.of("ben 21 2", "chen 21 1", "asha 17 1"));
        check("L3 report empty", report(List.of()), List.of());

        System.out.println(passed + " passed, " + failed + " failed");
    }
}
