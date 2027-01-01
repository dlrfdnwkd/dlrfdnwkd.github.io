import java.util.concurrent.TimeUnit;

/** 기다리는 시간이 끝나도 실행한 프로그램은 끝나지 않는 것을 보여 준다. 실행: java "-Dfile.encoding=UTF-8" examples/process-timeout/ProcessTimeout.java */
public class ProcessTimeout {
    static final int TIMEOUT = 4;

    /** 이 파일을 다른 프로그램처럼 따로 실행한다. */
    static ProcessBuilder child(String mode) {
        String java = ProcessHandle.current().info().command().orElse("java");
        return new ProcessBuilder(java, "examples/process-timeout/ProcessTimeout.java", mode).redirectErrorStream(true);
    }

    public static void main(String[] args) throws Exception {
        if (args.length > 0) {
            if (args[0].equals("sleep")) Thread.sleep(60_000);
            if (args[0].equals("print")) for (int i = 0; i < 20_000; i++) System.out.println("convert line " + i);
            return;
        }

        System.out.println("1. 기다리기만 하기");
        Process waiting = child("sleep").start();
        System.out.println("   시간 안에 끝남: " + waiting.waitFor(TIMEOUT, TimeUnit.SECONDS));
        System.out.println("   아직 살아 있음: " + waiting.isAlive());
        try {
            waiting.exitValue();
        } catch (IllegalThreadStateException e) {
            System.out.println("   종료 값 읽기: " + e.getClass().getSimpleName());
        }

        System.out.println("2. 강제로 끝내고, 끝날 때까지 기다리기");
        waiting.destroyForcibly();
        System.out.println("   끝남: " + waiting.waitFor(TIMEOUT, TimeUnit.SECONDS));
        System.out.println("   아직 살아 있음: " + waiting.isAlive());

        System.out.println("3. 많이 출력하는 프로그램의 출력을 읽지 않기");
        Process blocked = child("print").start();
        System.out.println("   시간 안에 끝남: " + blocked.waitFor(TIMEOUT, TimeUnit.SECONDS));
        blocked.destroyForcibly().waitFor();

        System.out.println("4. 출력을 버리기");
        Process discarded = child("print").redirectOutput(ProcessBuilder.Redirect.DISCARD).start();
        System.out.println("   시간 안에 끝남: " + discarded.waitFor(TIMEOUT, TimeUnit.SECONDS));
        discarded.destroyForcibly().waitFor();
    }
}
