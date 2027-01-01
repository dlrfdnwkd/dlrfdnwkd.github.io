import java.util.*;
import java.util.function.UnaryOperator;

/** 눈에 안 보이는 글자 때문에 같은 번호를 못 찾는 것을 보여 준다. 실행: java "-Dfile.encoding=UTF-8" examples/invisible-space/InvisibleSpace.java */
public class InvisibleSpace {
    static final Map<String, String> parts = Map.of("AB-100", "볼트");

    static final Map<String, String> inputs = new LinkedHashMap<>();
    static {
        inputs.put("그대로", "AB-100");
        inputs.put("끝에 줄바꿈", "AB-100\n");
        inputs.put("가운데 줄바꿈", "AB-\n100");
        inputs.put("끝에 NBSP", "AB-100\u00a0");
    }

    /** \s는 줄바꿈과 탭, \p{Z}는 NBSP 같은 특수 공백을 맡는다. */
    static String clean(String value) {
        return value.replaceAll("[\\s\\p{Z}]", "");
    }

    /** 찾을 때는 그대로, 만들 때는 앞뒤를 정리한다. 서로 달라서 어긋난다. */
    static void findOrCreate(String no) {
        System.out.println("   찾기: " + (parts.containsKey(no) ? "있음" : "없음"));
        if (!parts.containsKey(no)) {
            System.out.println("   새로 만들기: " + (parts.containsKey(no.trim()) ? "오류, 이미 있는 번호" : "성공"));
        }
    }

    /** 보이지 않는 글자를 [번호]로 바꿔 보여 준다. */
    static String show(String value) {
        StringBuilder result = new StringBuilder();
        for (char c : value.toCharArray()) {
            if (c > ' ' && c < 127) result.append(c);
            else result.append(String.format("[%04X]", (int) c));
        }
        return result.toString();
    }

    static void find(String title, UnaryOperator<String> rule) {
        System.out.println(title);
        inputs.forEach((name, value) -> System.out.println("   " + name + ": " + parts.getOrDefault(rule.apply(value), "못 찾음")));
    }

    public static void main(String[] args) {
        System.out.println("1. 보이지 않는 글자 보기");
        inputs.forEach((name, value) -> System.out.println("   " + name + ": " + show(value) + ", 길이 " + value.length()));
        find("2. 그대로 찾기", value -> value);
        find("3. trim()으로 정리하기", String::trim);
        find("4. \\s를 모두 지우기", value -> value.replaceAll("\\s", ""));
        find("5. NBSP까지 모두 지우기", InvisibleSpace::clean);

        System.out.println("6. 찾기와 만들기의 정리 방법이 다를 때");
        findOrCreate("AB-100\n");

        System.out.println("7. 모두 지우면 같아지는 이름");
        for (String name : List.of("수량 합계", "수 량합계")) System.out.println("   \"" + name + "\" → \"" + clean(name) + "\"");
    }
}
