import java.util.List;

// Day 2, Concepts 5 and 6: working with single characters, and building Strings efficiently.
// Run:  java CharactersAndBuilding.java
//
// Expected output:
//   R2-D2 has 2 letters, 2 digits, 1 other
//   '7' - '0' = 7
//   digits of "4071" add up to 12
//   reversed: olleh
//   built: apple, banana, cherry
//   joined: apple | banana | cherry
public class CharactersAndBuilding {
    public static void main(String[] args) {
        // toCharArray gives you a char[] you can loop over.
        String code = "R2-D2";
        int letters = 0, digits = 0, other = 0;
        for (char c : code.toCharArray()) {
            if (Character.isLetter(c)) letters++;
            else if (Character.isDigit(c)) digits++;
            else other++;
        }
        System.out.println(code + " has " + letters + " letters, " + digits + " digits, " + other + " other");

        // A char is stored as a number. Digit characters are consecutive: '0'=48, '1'=49 ... '9'=57.
        // So subtracting '0' turns a digit character into its numeric value.
        System.out.println("'7' - '0' = " + ('7' - '0'));

        int sum = 0;
        for (char c : "4071".toCharArray()) {
            sum += c - '0';
        }
        System.out.println("digits of \"4071\" add up to " + sum);

        // StringBuilder: a String you can change in place. Use it when building text in a loop.
        StringBuilder sb = new StringBuilder("hello");
        sb.reverse();
        System.out.println("reversed: " + sb);

        List<String> fruits = List.of("apple", "banana", "cherry");
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < fruits.size(); i++) {
            if (i > 0) out.append(", ");     // separator only BETWEEN items
            out.append(fruits.get(i));
        }
        System.out.println("built: " + out.toString());

        // String.join does the "separator between items" job for you.
        System.out.println("joined: " + String.join(" | ", fruits));
    }
}
