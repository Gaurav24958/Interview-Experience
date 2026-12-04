// Day 2, Concepts 2 and 3: searching inside a String, cutting pieces out, cleaning spaces.
// Run:  java SearchingAndCutting.java
//
// Expected output:
//   indexOf('@') = 5
//   indexOf("#") = -1
//   contains("library") ? true
//   startsWith("book-") ? true
//   endsWith(".pdf") ? true
//   user = alice
//   domain = library.org
//   substring(at) = @library.org
//   [  hello  ] -> trim -> [hello]
//   [\u2003hello\u2003] -> trim -> length 7, strip -> length 5
//   isEmpty("   ") ? false
//   isBlank("   ") ? true
public class SearchingAndCutting {
    public static void main(String[] args) {
        String email = "alice@library.org";

        // indexOf returns the position of the first match, or -1 if there is none.
        int at = email.indexOf('@');
        System.out.println("indexOf('@') = " + at);
        System.out.println("indexOf(\"#\") = " + email.indexOf("#"));

        System.out.println("contains(\"library\") ? " + email.contains("library"));

        String file = "book-042.pdf";
        System.out.println("startsWith(\"book-\") ? " + file.startsWith("book-"));
        System.out.println("endsWith(\".pdf\") ? " + file.endsWith(".pdf"));

        // substring(begin, end): begin is included, end is NOT included.
        // a l i c e @ l i b r a r y . o r g
        // 0 1 2 3 4 5 6 ...
        String user = email.substring(0, at);        // positions 0..4
        String domain = email.substring(at + 1);     // from 6 to the end
        System.out.println("user = " + user);
        System.out.println("domain = " + domain);
        System.out.println("substring(at) = " + email.substring(at));      // begin is included, so the @ stays

        // trim() removes ordinary spaces/tabs/newlines from both ends.
        System.out.println("[  hello  ] -> trim -> [" + "  hello  ".trim() + "]");

        // strip() also removes Unicode whitespace, such as the "em space" \u2003.
        String fancy = "\u2003hello\u2003";
        System.out.println("[\\u2003hello\\u2003] -> trim -> length " + fancy.trim().length()
                + ", strip -> length " + fancy.strip().length());

        // isEmpty: length is 0.  isBlank: length is 0 OR only whitespace.
        System.out.println("isEmpty(\"   \") ? " + "   ".isEmpty());
        System.out.println("isBlank(\"   \") ? " + "   ".isBlank());
    }
}
