import java.util.*;

/** 실패가 있을 때 동기화 시각을 옮기면 데이터가 빠지는 것을 보여 준다. 실행: java "-Dfile.encoding=UTF-8" examples/sync-time/SyncTime.java */
public class SyncTime {
    record Item(String id, int changedAt) {}

    static final List<Item> SOURCE = List.of(new Item("A", 1), new Item("B", 2), new Item("C", 3));

    static void run(String title, boolean moveTimeEvenIfFailed) {
        System.out.println(title);
        Set<String> saved = new TreeSet<>();
        int lastTime = 0;
        for (int round = 1; round <= 2; round++) {
            int from = lastTime;
            int now = 10 * round;                       // 읽기 전에 시각을 정해 둔다
            boolean failed = false;
            List<String> read = new ArrayList<>();
            for (Item item : SOURCE) {
                if (item.changedAt() <= from || item.changedAt() > now) continue;
                read.add(item.id());
                if (item.id().equals("B") && round == 1) {   // B는 첫 회차에만 실패한다
                    failed = true;
                    continue;                           // 하나가 실패해도 나머지는 계속한다
                }
                saved.add(item.id());                   // 이미 있으면 덮어쓴다
            }
            if (!failed || moveTimeEvenIfFailed) lastTime = now;
            System.out.println("  " + round + "회차: 읽음 " + read + ", 저장됨 " + saved);
        }
    }

    public static void main(String[] args) {
        run("실패해도 시각을 옮긴다", true);
        run("모두 성공했을 때만 시각을 옮긴다", false);
    }
}
