import java.util.*;

/** 서버 두 대에서 한 대만 상태를 알 때 생기는 일을 보여 준다. 실행: java "-Dfile.encoding=UTF-8" examples/multi-server/MultiServer.java */
public class MultiServer {
    /** 모든 서버가 함께 보는 곳. 실제로는 DB나 Redis가 맡는다. */
    static class SharedStore {
        boolean editMode;
        int reads;
        boolean read() {
            reads++;
            return editMode;
        }
    }

    interface Server {
        void turnOn();
        void turnOff();
        boolean canWrite(int second);
    }

    /** 1. 자기 메모리에만 적는다. */
    static class MemoryServer implements Server {
        boolean editMode;
        public void turnOn() { editMode = true; }
        public void turnOff() { editMode = false; }
        public boolean canWrite(int second) { return editMode; }
    }

    /** 2. 요청마다 함께 보는 곳을 읽는다. */
    static class SharedServer implements Server {
        final SharedStore store;
        SharedServer(SharedStore store) { this.store = store; }
        public void turnOn() { store.editMode = true; }
        public void turnOff() { store.editMode = false; }
        public boolean canWrite(int second) { return store.read(); }
    }

    /** 3. 읽은 값을 3초 동안 기억한다. */
    static class CachedServer extends SharedServer {
        boolean cached;
        int expiresAt;
        CachedServer(SharedStore store) { super(store); }
        @Override public boolean canWrite(int second) {
            if (second >= expiresAt) {
                cached = store.read();
                expiresAt = second + 3;
            }
            return cached;
        }
    }

    /** 1초마다 요청이 오고, 서버 A와 B가 번갈아 받는다. 켜고 끄는 요청은 늘 A가 받는다. */
    static void run(String title, Server a, Server b, SharedStore store) {
        List<Server> servers = List.of(a, b);
        StringBuilder line = new StringBuilder();
        for (int second = 0; second < 12; second++) {
            if (second == 2) a.turnOn();
            if (second == 8) a.turnOff();
            line.append(servers.get(second % 2).canWrite(second) ? "O" : "X");
        }
        System.out.println(title + ": " + line + (store == null ? "" : " (저장소 읽기 " + store.reads + "번)"));
    }

    public static void main(String[] args) {
        System.out.println("원하는 결과: XXOOOOOOXXXX");
        run("1. 각자 메모리", new MemoryServer(), new MemoryServer(), null);
        SharedStore shared = new SharedStore();
        run("2. 함께 보는 곳", new SharedServer(shared), new SharedServer(shared), shared);
        SharedStore cached = new SharedStore();
        run("3. 3초 기억하기", new CachedServer(cached), new CachedServer(cached), cached);
    }
}
