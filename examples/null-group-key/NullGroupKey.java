import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/** groupingBy는 null 열쇠를 받지 않는 것을 보여 준다. 실행: java "-Dfile.encoding=UTF-8" examples/null-group-key/NullGroupKey.java */
public class NullGroupKey {
    record Order(int no, String place) {}

    static final List<Order> orders = List.of(new Order(1, "서울"), new Order(2, null), new Order(3, "서울"), new Order(4, ""));

    static void print(String title, Function<Order, String> key) {
        System.out.println(title);
        try {
            Map<String, List<Integer>> map = orders.stream().collect(Collectors.groupingBy(
                    key, TreeMap::new, Collectors.mapping(Order::no, Collectors.toList())));
            map.forEach((k, v) -> System.out.println("   \"" + k + "\" → " + v));
        } catch (NullPointerException e) {
            System.out.println("   NullPointerException: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        Map<String, Integer> map = new HashMap<>();
        map.put(null, 1);
        System.out.println("1. HashMap에 null 열쇠 넣기: " + map);
        print("2. 배송지로 묶기", Order::place);
        print("3. 글자를 붙여 묶기", o -> "배송지: " + o.place());
        print("4. null을 빈 글자로 바꿔 묶기", o -> Objects.toString(o.place(), ""));
        print("5. null에 이름을 붙여 묶기", o -> Objects.toString(o.place(), "(미정)"));
    }
}
