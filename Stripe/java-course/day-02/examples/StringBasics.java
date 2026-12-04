// Day 2, Concept 1: what a String is.
// Run:  java StringBasics.java
//
// Expected output:
//   length = 5
//   first char = m, last char = o
//   original after toUpperCase: mango
//   new string: MANGO
//   a == b ? false
//   a.equals(b) ? true
//   "Mango".equals("mango") ? false
//   "Mango".equalsIgnoreCase("mango") ? true
public class StringBasics {
    public static void main(String[] args) {
        String fruit = "mango";

        // A String is a sequence of characters, numbered from 0.
        // m=0, a=1, n=2, g=3, o=4
        System.out.println("length = " + fruit.length());
        System.out.println("first char = " + fruit.charAt(0) + ", last char = " + fruit.charAt(fruit.length() - 1));

        // Strings are IMMUTABLE: methods never change the original, they return a new String.
        String loud = fruit.toUpperCase();
        System.out.println("original after toUpperCase: " + fruit);
        System.out.println("new string: " + loud);

        // == asks "is this the SAME object in memory?"
        // .equals asks "do these hold the SAME characters?"
        String a = "kiwi";
        String b = new String("kiwi");   // forces a second, separate object with the same text
        System.out.println("a == b ? " + (a == b));
        System.out.println("a.equals(b) ? " + a.equals(b));

        System.out.println("\"Mango\".equals(\"mango\") ? " + "Mango".equals("mango"));
        System.out.println("\"Mango\".equalsIgnoreCase(\"mango\") ? " + "Mango".equalsIgnoreCase("mango"));
    }
}
