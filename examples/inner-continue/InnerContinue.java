import java.util.*;

/** 안쪽 반복문의 continue는 바깥 반복을 건너뛰지 못하는 것을 보여 준다. 실행: java "-Dfile.encoding=UTF-8" examples/inner-continue/InnerContinue.java */
public class InnerContinue {
    static final List<String> invited = List.of("가람", "나래", "다온", "라온");
    static final List<String> answered = List.of("라온", "나래");

    static void wrong() {
        for (String guest : invited) {
            for (String name : answered) {
                if (guest.equals(name)) continue;
            }
            remind(guest);
        }
    }

    static void label() {
        guests:
        for (String guest : invited) {
            for (String name : answered) {
                if (guest.equals(name)) continue guests;
            }
            remind(guest);
        }
    }

    static void set() {
        Set<String> done = new HashSet<>(answered);
        for (String guest : invited) {
            if (!done.contains(guest)) remind(guest);
        }
    }

    static void remind(String guest) {
        System.out.println("   " + guest + "에게 다시 물어보기");
    }

    /** 초대한 사람과 답한 사람이 n명씩이고 한 명도 겹치지 않을 때의 확인 횟수 */
    static void count(int n) {
        long loop = 0;
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) loop++;
        System.out.printf("   %,d명씩: 반복문 %,d번 비교, Set %,d번 찾기%n", n, loop, n);
    }

    public static void main(String[] args) {
        System.out.println("초대한 사람: " + invited);
        System.out.println("이미 답한 사람: " + answered);
        System.out.println("1. 안쪽에서 continue");
        wrong();
        System.out.println("2. Set으로 확인");
        set();
        System.out.println("3. 이름표를 붙인 continue");
        label();
        System.out.println("4. 확인하는 횟수");
        count(100);
        count(10_000);
    }
}
