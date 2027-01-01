import java.util.*;

/** 연결하면 하위 부품까지 연결하는 코드가 자기 자신을 다시 부르는 일을 보여 준다. 실행: java "-Dfile.encoding=UTF-8" examples/endless-hook/EndlessHook.java */
public class EndlessHook {
    static final Map<String, List<String>> DESK = Map.of(
        "책상", List.of("상판", "다리"),
        "다리", List.of("나사"));
    /** 잘못 입력되어 서로를 하위 부품으로 가진 자료 */
    static final Map<String, List<String>> LOOP = Map.of("가", List.of("나"), "나", List.of("가"));

    static class Task {
        final Map<String, List<String>> children;
        final boolean checkCaller;
        final boolean skipVisited;
        final List<String> calls = new ArrayList<>();
        final Set<String> visited = new HashSet<>();

        Task(Map<String, List<String>> children, boolean checkCaller, boolean skipVisited) {
            this.children = children;
            this.checkCaller = checkCaller;
            this.skipVisited = skipVisited;
        }

        void link(String part, boolean byUser) {
            calls.add(part);
            if (byUser || !checkCaller) linkWithChildren(part);
        }

        void linkWithChildren(String part) {
            if (skipVisited && !visited.add(part)) return;
            link(part, false);
            for (String child : children.getOrDefault(part, List.of())) linkWithChildren(child);
        }
    }

    static void run(String title, Task task, String part) {
        System.out.println(title);
        String result = "끝남";
        try {
            task.link(part, true);
        } catch (StackOverflowError e) {
            result = e.getClass().getSimpleName();
        }
        boolean many = task.calls.size() > 10;
        System.out.println("   부른 순서: " + String.join(", ", task.calls.subList(0, Math.min(5, task.calls.size()))) + (many ? ", ..." : ""));
        System.out.println("   결과: " + result);
    }

    public static void main(String[] args) {
        run("1. 누가 불렀는지 구분하지 않기", new Task(DESK, false, false), "책상");
        run("2. 사용자가 한 일일 때만 하위 부품 찾기", new Task(DESK, true, false), "책상");
        run("3. 2번에 서로를 가리키는 자료 넣기", new Task(LOOP, true, false), "가");
        run("4. 이미 지나온 부품은 건너뛰기", new Task(LOOP, true, true), "가");
        run("5. 구분하지 않고 건너뛰기만 하기", new Task(DESK, false, true), "책상");
    }
}
