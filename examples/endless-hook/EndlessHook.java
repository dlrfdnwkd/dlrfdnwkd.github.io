import java.util.*;

/** 자동으로 실행되는 코드가 자기를 실행시킨 일을 다시 일으키는 것을 보여 준다. 실행: java "-Dfile.encoding=UTF-8" examples/endless-hook/EndlessHook.java */
public class EndlessHook {
    static final List<String> room = new ArrayList<>();

    /** 글이 올라오면 자동으로 답장한다. 답장도 글이라서 다시 답장한다. */
    static class Wrong {
        static void post(String text) {
            room.add(text);
            autoReply();
        }

        static void autoReply() {
            post("확인했습니다");
        }
    }

    /** 사람이 올리는 문과 자동 답장이 올리는 문을 나눈다. */
    static class Fixed {
        static void postByPerson(String text) {
            room.add(text);
            postByBot("확인했습니다");
        }

        static void postByBot(String text) {
            room.add(text);
        }
    }

    static void chat(String title, Runnable work) {
        System.out.println(title);
        room.clear();
        String result = "끝남";
        try {
            work.run();
        } catch (StackOverflowError e) {
            result = e.getClass().getSimpleName();
        }
        System.out.println("   올라온 글: " + shorten(room));
        System.out.println("   결과: " + result);
    }

    /** 메일을 받은 사람이 정해 둔 다음 사람에게 전달한다. 예제가 끝나도록 1,000번에서 멈춘다. */
    static void forward(String title, Map<String, String> next, boolean stopAtSeen) {
        System.out.println(title);
        List<String> received = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        String person = "가람";
        while (person != null && received.size() < 1000 && (!stopAtSeen || seen.add(person))) {
            received.add(person);
            person = next.get(person);
        }
        System.out.println("   받은 사람: " + shorten(received));
        System.out.println("   결과: " + (received.size() == 1000 ? "1,000번에서 억지로 멈춤" : "끝남"));
    }

    static String shorten(List<String> list) {
        return String.join(", ", list.subList(0, Math.min(5, list.size()))) + (list.size() > 5 ? ", ..." : "");
    }

    public static void main(String[] args) {
        chat("1. 답장이 다시 답장을 부르기", () -> Wrong.post("안녕하세요"));
        chat("2. 사람과 자동 답장을 나누기", () -> Fixed.postByPerson("안녕하세요"));
        Map<String, String> circle = Map.of("가람", "나래", "나래", "가람");
        forward("3. 서로에게 전달하도록 설정하기", circle, false);
        forward("4. 이미 받은 사람에게서 멈추기", circle, true);
    }
}
