import java.util.*;

/** 프레임마다 조금씩 다르게 읽은 번호에서 하나를 정한다. 실행: java "-Dfile.encoding=UTF-8" examples/majority-vote/MajorityVote.java */
public class MajorityVote {
    record Digit(int value, int x) {}

    /** 찾은 순서가 아니라 화면 왼쪽부터 읽는다. */
    static String read(List<Digit> found) {
        StringBuilder number = new StringBuilder();
        found.stream().sorted(Comparator.comparingInt(Digit::x)).forEach(digit -> number.append(digit.value()));
        return number.toString();
    }

    /** 자리마다 가장 많이 나온 숫자를 고른다. */
    static String vote(List<String> frames) {
        StringBuilder result = new StringBuilder();
        for (int position = 0; position < 6; position++) {
            int[] count = new int[10];
            for (String frame : frames) count[frame.charAt(position) - '0']++;
            int best = 0;
            for (int digit = 1; digit < 10; digit++) if (count[digit] > count[best]) best = digit;
            result.append(best);
        }
        return result.toString();
    }

    public static void main(String[] args) {
        System.out.println(read(List.of(new Digit(3, 70), new Digit(1, 10), new Digit(6, 160),
            new Digit(2, 40), new Digit(5, 130), new Digit(4, 100))));
        System.out.println(vote(List.of("123456", "123956", "128456")));
        System.out.println(vote(List.of("123956", "123956", "123456")));
    }
}
