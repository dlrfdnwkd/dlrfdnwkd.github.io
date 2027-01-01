import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

/** SimpleDateFormat 하나를 여러 스레드가 함께 쓰면 날짜가 섞이는 것을 보여 준다. 실행: java "-Dfile.encoding=UTF-8" examples/shared-date-format/SharedDateFormat.java */
public class SharedDateFormat {
    static final int TIMES = 100_000;

    static final SimpleDateFormat shared = new SimpleDateFormat("yyyy-MM-dd");
    static final ThreadLocal<SimpleDateFormat> perThread =
            ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd"));
    static final DateTimeFormatter modern = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /** 스레드마다 자기 날짜 하나만 계속 글자로 바꾸고, 다른 글자가 나오면 센다. */
    static void run(String title, int threads, Function<LocalDate, String> format) throws Exception {
        AtomicInteger wrong = new AtomicInteger();
        AtomicInteger error = new AtomicInteger();
        Queue<String> samples = new ConcurrentLinkedQueue<>();
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        for (int i = 0; i < threads; i++) {
            LocalDate mine = LocalDate.of(2001 + i, 1 + i, 11 + i);
            pool.submit(() -> {
                start.await();
                for (int n = 0; n < TIMES; n++) {
                    try {
                        String result = format.apply(mine);
                        if (!result.equals(mine.toString())) {
                            if (wrong.incrementAndGet() <= 3) samples.add(mine + " → " + result);
                        }
                    } catch (RuntimeException e) {
                        if (error.incrementAndGet() == 1) samples.add("첫 예외: " + e.getClass().getSimpleName());
                    }
                }
                return null;
            });
        }
        start.countDown();
        pool.shutdown();
        if (!pool.awaitTermination(30, TimeUnit.SECONDS)) throw new IllegalStateException("끝나지 않음");
        System.out.printf("%s%n   %,d번 가운데 틀린 날짜 %,d번, 예외 %,d번%n", title, threads * TIMES, wrong.get(), error.get());
        samples.forEach(s -> System.out.println("   " + s));
    }

    static Date toDate(LocalDate d) {
        return Date.from(d.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    public static void main(String[] args) throws Exception {
        run("1. 하나를 혼자 쓰기", 1, d -> shared.format(toDate(d)));
        run("2. 하나를 여덟 스레드가 함께 쓰기", 8, d -> shared.format(toDate(d)));
        run("3. 스레드마다 하나씩 쓰기", 8, d -> perThread.get().format(toDate(d)));
        run("4. DateTimeFormatter를 함께 쓰기", 8, d -> modern.format(d));
    }
}
