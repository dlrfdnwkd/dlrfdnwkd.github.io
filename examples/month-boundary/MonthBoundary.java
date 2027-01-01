import java.time.*;
import java.util.*;

/** 기간의 끝을 어떻게 적느냐에 따라 월별 합계가 달라지는 것을 보여 준다. 실행: java "-Dfile.encoding=UTF-8" examples/month-boundary/MonthBoundary.java */
public class MonthBoundary {
    record Expense(LocalDateTime at, int amount) {}

    static final List<Expense> EXPENSES = List.of(
        new Expense(LocalDateTime.of(2026, 10, 31, 0, 0), 100),
        new Expense(LocalDateTime.of(2026, 10, 31, 15, 0), 200),
        new Expense(LocalDateTime.of(2026, 11, 1, 0, 0), 1000),
        new Expense(LocalDateTime.of(2026, 11, 1, 9, 0), 2000));

    interface End { boolean includes(LocalDateTime at, LocalDateTime to); }

    static int sum(LocalDateTime from, LocalDateTime to, End end) {
        return EXPENSES.stream().filter(e -> !e.at().isBefore(from) && end.includes(e.at(), to)).mapToInt(Expense::amount).sum();
    }

    static void run(String title, End end) {
        int october = sum(LocalDateTime.of(2026, 10, 1, 0, 0), LocalDateTime.of(2026, 10, 31, 0, 0), end);
        int november = sum(LocalDateTime.of(2026, 11, 1, 0, 0), LocalDateTime.of(2026, 11, 30, 0, 0), end);
        int picked = sum(LocalDateTime.of(2026, 10, 1, 0, 0), LocalDateTime.of(2026, 10, 31, 23, 59, 59), end);
        System.out.printf("%s: 10월 %d, 11월 %d, 더하면 %d / 10월 31일 23:59:59까지 고르면 %d%n", title, october, november, october + november, picked);
    }

    public static void main(String[] args) {
        System.out.println("전체 지출: " + EXPENSES.stream().mapToInt(Expense::amount).sum());
        run("1. at <= 끝 날", (at, to) -> !at.isAfter(to));
        run("2. at <= 끝 날 + 1일", (at, to) -> !at.isAfter(to.plusDays(1)));
        run("3. at < 끝 날의 0시 + 1일", (at, to) -> at.isBefore(to.toLocalDate().plusDays(1).atStartOfDay()));
    }
}
