import java.util.*;
import java.util.stream.*;

/** 한 건씩 묻기, 같은 답 다시 쓰기, 한 번에 묻기를 비교한다. 실행: java "-Dfile.encoding=UTF-8" examples/batch-query/BatchQuery.java */
public class BatchQuery {
    static int queries;

    /** DB에 한 번 다녀오는 데 2ms가 걸린다고 흉내 낸다. */
    static Map<Integer, Boolean> findPermissions(Collection<Integer> ids) {
        queries++;
        try {
            Thread.sleep(2);
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
        return ids.stream().collect(Collectors.toMap(id -> id, id -> id % 3 != 0));
    }

    static long oneByOne(List<Integer> rows) {
        return rows.stream().filter(id -> findPermissions(List.of(id)).get(id)).count();
    }

    static long reuse(List<Integer> rows) {
        Map<Integer, Boolean> known = new HashMap<>();
        return rows.stream().filter(id -> known.computeIfAbsent(id, key -> findPermissions(List.of(key)).get(key))).count();
    }

    static long allAtOnce(List<Integer> rows) {
        Map<Integer, Boolean> permissions = findPermissions(new HashSet<>(rows));
        return rows.stream().filter(permissions::get).count();
    }

    interface Way { long run(List<Integer> rows); }

    static void measure(String name, Way way, List<Integer> rows) {
        queries = 0;
        long start = System.nanoTime();
        long visible = way.run(rows);
        System.out.printf("%s: 조회 %d번, %dms, 보이는 행 %d개%n", name, queries, (System.nanoTime() - start) / 1_000_000, visible);
    }

    public static void main(String[] args) {
        // 1,000행이지만 부품 종류는 200가지다
        List<Integer> rows = IntStream.range(0, 1000).map(i -> i % 200).boxed().toList();
        measure("한 건씩 묻기", BatchQuery::oneByOne, rows);
        measure("같은 답 다시 쓰기", BatchQuery::reuse, rows);
        measure("한 번에 묻기", BatchQuery::allAtOnce, rows);
    }
}
