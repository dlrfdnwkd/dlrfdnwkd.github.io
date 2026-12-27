package example;

import org.springframework.aop.support.AopUtils;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootApplication
public class TransactionalExample {
    interface Action { void run() throws Exception; }

    public static void main(String[] args) {
        SpringApplication.run(TransactionalExample.class, "--spring.main.banner-mode=off", "--logging.level.root=warn");
    }

    @Bean
    CommandLineRunner run(OrderService orders, JdbcTemplate jdbc) {
        return args -> {
            jdbc.execute("CREATE TABLE orders (name VARCHAR(20) NOT NULL)");
            jdbc.execute("CREATE TABLE order_item (name VARCHAR(20) NOT NULL)");
            System.out.println("프록시인가: " + AopUtils.isAopProxy(orders));

            check(jdbc, "1. 트랜잭션 없음", orders::noTransaction);
            check(jdbc, "2. 트랜잭션 있음", orders::withTransaction);
            check(jdbc, "3. 같은 클래스에서 부름", orders::callInside);
            check(jdbc, "4. 예외를 잡고 넘어감", orders::catchAndIgnore);
            check(jdbc, "5. 체크 예외", orders::checkedException);
            check(jdbc, "6. 체크 예외 + rollbackFor", orders::checkedExceptionWithRollbackFor);
        };
    }

    private static void check(JdbcTemplate jdbc, String title, Action action) {
        jdbc.update("DELETE FROM orders");
        String error = "없음";
        try {
            action.run();
        } catch (Exception e) {
            error = e.getClass().getSimpleName();
        }
        int left = jdbc.queryForObject("SELECT COUNT(*) FROM orders", Integer.class);
        System.out.println(title + " → 남은 주문 " + left + "건, 밖으로 나온 예외: " + error);
    }
}
