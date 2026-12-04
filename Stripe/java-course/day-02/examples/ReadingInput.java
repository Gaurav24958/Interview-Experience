import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;

// Day 2, Concept 9: reading input that is typed in or piped in (standard input).
// Run (pipes three lines into the program):
//   printf 'alice\n\n  bob  \ncarol\n' | java ReadingInput.java
//
// Expected output:
//   read 4 lines
//   line 1: [alice]
//   line 2: [] (blank, skipped)
//   line 3: [bob]
//   line 4: [carol]
public class ReadingInput {
    public static void main(String[] args) throws IOException {
        // System.in       : raw bytes arriving at the program
        // InputStreamReader: turns bytes into characters
        // BufferedReader   : reads characters in big chunks and lets us ask for whole lines
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        List<String> lines = reader.lines().toList();

        System.out.println("read " + lines.size() + " lines");
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank()) {
                System.out.println("line " + (i + 1) + ": [] (blank, skipped)");
                continue;
            }
            System.out.println("line " + (i + 1) + ": [" + line.strip() + "]");
        }
    }
}
