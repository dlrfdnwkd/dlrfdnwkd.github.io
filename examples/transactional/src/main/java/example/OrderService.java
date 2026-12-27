package example;

import java.io.IOException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    private final JdbcTemplate jdbc;

    public OrderService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // 1. 트랜잭션이 없다
    public void noTransaction() {
        saveOrder();
        failWhileSavingItem();
    }

    // 2. 트랜잭션으로 묶었다
    @Transactional
    public void withTransaction() {
        saveOrder();
        failWhileSavingItem();
    }

    // 3. 같은 클래스 안에서 부른다
    public void callInside() {
        this.withTransaction();
    }

    // 4. 예외를 잡고 넘어간다
    @Transactional
    public void catchAndIgnore() {
        saveOrder();
        try {
            failWhileSavingItem();
        } catch (RuntimeException e) {
            // 아무것도 하지 않는다
        }
    }

    // 5. 체크 예외가 나간다
    @Transactional
    public void checkedException() throws IOException {
        saveOrder();
        throw new IOException("파일을 읽지 못함");
    }

    // 6. 체크 예외에도 롤백하게 한다
    @Transactional(rollbackFor = IOException.class)
    public void checkedExceptionWithRollbackFor() throws IOException {
        saveOrder();
        throw new IOException("파일을 읽지 못함");
    }

    private void saveOrder() {
        jdbc.update("INSERT INTO orders (name) VALUES ('주문')");
    }

    private void failWhileSavingItem() {
        jdbc.update("INSERT INTO order_item (name) VALUES (NULL)");   // NOT NULL이라 실패한다
    }
}
