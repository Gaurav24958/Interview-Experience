import java.util.ArrayList;
import java.util.List;

// Day 2, Concept 10: putting it all together. Parse messy CSV text ONCE into clean records,
// and collect an error message for every bad line instead of crashing.
//
// Original teaching scenario: a school's exam-score export with columns  student,subject,score
//
// Run:  java CsvParsingBasics.java
//
// Expected output:
//   Valid rows:
//     Score[student=Asha, subject=maths, score=91]
//     Score[student=Ben, subject=physics, score=78]
//     Score[student=Chen, subject=art, score=0]
//   Errors:
//     line 4: expected 3 fields but found 2
//     line 6: score is not a number: 'eighty'
//     line 7: student is missing
public class CsvParsingBasics {

    record Score(String student, String subject, int score) {}

    record ParseResult(List<Score> valid, List<String> errors) {}

    static ParseResult parse(String raw) {
        List<Score> valid = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        String[] lines = raw.split("\n");
        for (int i = 0; i < lines.length; i++) {
            int lineNo = i + 1;              // humans count lines from 1
            String line = lines[i];

            if (line.isBlank()) continue;
            if (lineNo == 1 && line.strip().toLowerCase().startsWith("student,")) continue; // header

            String[] f = line.split(",", -1);
            if (f.length != 3) {
                errors.add("line " + lineNo + ": expected 3 fields but found " + f.length);
                continue;
            }

            String student = f[0].strip();
            String subject = f[1].strip().toLowerCase();
            String scoreText = f[2].strip();

            if (student.isEmpty()) {
                errors.add("line " + lineNo + ": student is missing");
                continue;
            }

            int score;
            try {
                score = Integer.parseInt(scoreText);
            } catch (NumberFormatException e) {
                errors.add("line " + lineNo + ": score is not a number: '" + scoreText + "'");
                continue;
            }

            valid.add(new Score(student, subject, score));
        }
        return new ParseResult(valid, errors);
    }

    public static void main(String[] args) {
        String raw = "student,subject,score\n"
                + "Asha, Maths ,91\n"
                + "  Ben,PHYSICS,  78\n"
                + "Dev,chemistry\n"
                + "\n"
                + "Eve,biology,eighty\n"
                + " ,history,65\n"
                + "Chen,art,0\n";

        ParseResult result = parse(raw);
        System.out.println("Valid rows:");
        for (Score s : result.valid()) System.out.println("  " + s);
        System.out.println("Errors:");
        for (String e : result.errors()) System.out.println("  " + e);
    }
}
