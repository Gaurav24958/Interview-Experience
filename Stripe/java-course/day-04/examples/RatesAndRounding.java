import java.math.BigDecimal;
import java.math.RoundingMode;

// Day 4, Concepts 4-5: why double rounding goes wrong, basis points, BigDecimal and rounding modes.
// Run: java RatesAndRounding.java
//
// Expected output:
//   Math.floor(0.29 * 100) = 28.0   (long)(4.35 * 100) = 434
//   Math.round(2.5)=3 Math.round(-2.5)=-2  (long)-2.7=-2 Math.floor(-2.7)=-3.0
//   bps down: 141   bps half up: 142
//   new BigDecimal("0.1") = 0.1   new BigDecimal(0.1) = 0.1000000000000000055511151231257827021181583404541015625
//   exact VAT = 141.750
//   FLOOR     141.75 -> 141   2.5 -> 2   -2.5 -> -3
//   CEILING   141.75 -> 142   2.5 -> 3   -2.5 -> -2
//   DOWN      141.75 -> 141   2.5 -> 2   -2.5 -> -2
//   HALF_UP   141.75 -> 142   2.5 -> 3   -2.5 -> -3
//   HALF_EVEN 141.75 -> 142   2.5 -> 2   -2.5 -> -2
//   VAT on 3 x 10c at 13.5%: per line = 3, on total = 4
public class RatesAndRounding {

    public static void main(String[] args) {
        System.out.println("Math.floor(0.29 * 100) = " + Math.floor(0.29 * 100) + "   (long)(4.35 * 100) = " + (long) (4.35 * 100));
        System.out.println("Math.round(2.5)=" + Math.round(2.5) + " Math.round(-2.5)=" + Math.round(-2.5)
                + "  (long)-2.7=" + (long) -2.7 + " Math.floor(-2.7)=" + Math.floor(-2.7));

        // Basis points: whole-number maths only
        long amount = 1050, bps = 1350;               // 13.5%
        System.out.println("bps down: " + (amount * bps / 10000) + "   bps half up: " + ((amount * bps + 5000) / 10000));

        // BigDecimal: construct from a String, choose the rounding mode
        System.out.println("new BigDecimal(\"0.1\") = " + new BigDecimal("0.1") + "   new BigDecimal(0.1) = " + new BigDecimal(0.1));
        BigDecimal vat = new BigDecimal(amount).multiply(new BigDecimal("13.5").movePointLeft(2));
        System.out.println("exact VAT = " + vat);
        for (RoundingMode mode : new RoundingMode[]{RoundingMode.FLOOR, RoundingMode.CEILING, RoundingMode.DOWN,
                RoundingMode.HALF_UP, RoundingMode.HALF_EVEN}) {
            System.out.println(String.format("%-9s 141.75 -> %s   2.5 -> %s   -2.5 -> %s", mode,
                    vat.setScale(0, mode), new BigDecimal("2.5").setScale(0, mode), new BigDecimal("-2.5").setScale(0, mode)));
        }

        // Rounding each line vs rounding the total
        long perLine = 0;
        for (int i = 0; i < 3; i++) {
            perLine += new BigDecimal(10).multiply(new BigDecimal("0.135")).setScale(0, RoundingMode.HALF_UP).longValueExact();
        }
        long onTotal = new BigDecimal(30).multiply(new BigDecimal("0.135")).setScale(0, RoundingMode.HALF_UP).longValueExact();
        System.out.println("VAT on 3 x 10c at 13.5%: per line = " + perLine + ", on total = " + onTotal);
    }
}
