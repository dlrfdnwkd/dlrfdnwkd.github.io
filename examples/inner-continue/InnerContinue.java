import java.util.*;

/** 안쪽 반복문의 continue는 바깥 반복을 건너뛰지 못하는 것을 보여 준다. 실행: java "-Dfile.encoding=UTF-8" examples/inner-continue/InnerContinue.java */
public class InnerContinue {
    record Part(int id, int no, String name) {}
    record Used(int partId, int no) {}

    static final List<Part> parts = List.of(new Part(1, 1, "상판"), new Part(2, 1, "다리 1"), new Part(2, 2, "다리 2"), new Part(3, 1, "나사"));
    static final List<Used> usedParts = List.of(new Used(2, 1), new Used(3, 1));

    static boolean isSame(Part part, Used used) {
        return used.partId() == part.id() && used.no() == part.no();
    }

    static List<String> wrong() {
        List<String> result = new ArrayList<>();
        for (Part part : parts) {
            for (Used used : usedParts) {
                if (isSame(part, used)) {
                    continue;
                }
            }
            result.add(part.name());
        }
        return result;
    }

    static List<String> label() {
        List<String> result = new ArrayList<>();
        parts:
        for (Part part : parts) {
            for (Used used : usedParts) {
                if (isSame(part, used)) {
                    continue parts;
                }
            }
            result.add(part.name());
        }
        return result;
    }

    static List<String> set() {
        Set<Used> usedSet = new HashSet<>(usedParts);
        List<String> result = new ArrayList<>();
        for (Part part : parts) {
            if (usedSet.contains(new Used(part.id(), part.no()))) {
                continue;
            }
            result.add(part.name());
        }
        return result;
    }

    /** 부품 n개와 쓴 부품 n개가 하나도 겹치지 않을 때의 비교 횟수 */
    static void count(int n) {
        long loop = 0;
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) loop++;
        System.out.printf("   %,d개씩: 반복문 %,d번 비교, Set %,d번 찾기%n", n, loop, n);
    }

    public static void main(String[] args) {
        System.out.println("이미 쓴 부품: 다리 1, 나사");
        System.out.println("1. 안쪽에서 continue: " + wrong());
        System.out.println("2. 이름표를 붙인 continue: " + label());
        System.out.println("3. Set으로 확인: " + set());
        System.out.println("4. 확인하는 횟수");
        count(100);
        count(10_000);
    }
}
