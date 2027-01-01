import java.math.BigDecimal;
import java.math.RoundingMode;

/** 나누어떨어지지 않는 수를 BigDecimal로 나누면 생기는 일을 보여 준다. 실행: java "-Dfile.encoding=UTF-8" examples/bigdecimal-divide/BigDecimalDivide.java */
public class BigDecimalDivide {
    static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    static String exact(int done, int total) {
        try {
            return BigDecimal.valueOf(done).divide(BigDecimal.valueOf(total)).toPlainString();
        } catch (ArithmeticException e) {
            return e.getClass().getSimpleName() + ": " + e.getMessage();
        }
    }

    static String roundFirst(int done, int total) {
        return BigDecimal.valueOf(done).divide(BigDecimal.valueOf(total), 1, RoundingMode.HALF_UP).multiply(HUNDRED) + "%";
    }

    static String roundLast(int done, int total) {
        return BigDecimal.valueOf(done).multiply(HUNDRED).divide(BigDecimal.valueOf(total), 1, RoundingMode.HALF_UP) + "%";
    }

    public static void main(String[] args) {
        System.out.println("1. 자릿수를 정하지 않고 나누기");
        for (int total : new int[] {2, 4, 3, 0}) System.out.println("   1 / " + total + " = " + exact(1, total));

        System.out.println("2. 먼저 반올림하고 100 곱하기 / 100을 곱하고 마지막에 반올림하기");
        for (int[] v : new int[][] {{1, 2}, {1, 3}, {2, 3}, {1, 30}}) {
            System.out.println("   " + v[0] + " / " + v[1] + ": " + roundFirst(v[0], v[1]) + " / " + roundLast(v[0], v[1]));
        }

        System.out.println("3. double로 계산하기");
        System.out.println("   1 / 3 = " + 1.0 / 3);
        System.out.println("   0.1 + 0.2 = " + (0.1 + 0.2));

        System.out.println("4. 0과 0.00 비교하기");
        BigDecimal zero = new BigDecimal("0.00");
        System.out.println("   equals: " + zero.equals(BigDecimal.ZERO) + ", compareTo: " + (zero.compareTo(BigDecimal.ZERO) == 0));
    }
}
