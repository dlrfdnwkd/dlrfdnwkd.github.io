import java.io.*;
import java.nio.file.*;

/** 읽을 파일을 쓰기용으로 먼저 열면 비워지는 것을 보여 준다. 실행: java "-Dfile.encoding=UTF-8" examples/zero-byte/ZeroByte.java */
public class ZeroByte {
    /** in을 읽어 도장을 더한 뒤 out에 쓴다. */
    static void stamp(Path in, OutputStream out) throws IOException {
        String text = Files.readString(in);
        System.out.println("   읽은 내용: \"" + text + "\"");
        if (text.isEmpty()) throw new IOException("빈 파일입니다");
        out.write((text + " [도장]").getBytes("UTF-8"));
    }

    static void copyThenStamp(Path in, OutputStream out) throws IOException {
        Path copy = Files.createTempFile("copy", ".txt");
        try {
            Files.copy(in, copy, StandardCopyOption.REPLACE_EXISTING);
            stamp(copy, out);
        } finally {
            Files.delete(copy);
        }
    }

    interface Work { void run(Path file) throws IOException; }

    static void run(String title, Work work) throws IOException {
        System.out.println(title);
        Path file = Files.writeString(Files.createTempFile("doc", ".txt"), "contract");
        try {
            work.run(file);
        } catch (IOException e) {
            System.out.println("   오류: " + e.getMessage());
        }
        System.out.println("   끝난 뒤 파일: \"" + Files.readString(file) + "\"");
        Files.delete(file);
    }

    public static void main(String[] args) throws IOException {
        run("1. 같은 파일을 쓰기용으로 열고 읽기", file -> {
            try (OutputStream out = new FileOutputStream(file.toFile())) {
                stamp(file, out);
            }
        });
        run("2. 함수 안에서 복사한 뒤 읽기", file -> {
            try (OutputStream out = new FileOutputStream(file.toFile())) {
                copyThenStamp(file, out);
            }
        });
        run("3. 먼저 복사하고, 그다음에 쓰기용으로 열기", file -> {
            Path copy = Files.createTempFile("copy", ".txt");
            try {
                Files.copy(file, copy, StandardCopyOption.REPLACE_EXISTING);
                try (OutputStream out = new FileOutputStream(file.toFile())) {
                    stamp(copy, out);
                }
            } finally {
                Files.delete(copy);
            }
        });
        run("4. 새 파일에 쓰고, 다 되면 바꾸기", file -> writeThenReplace(file, false));
        run("5. 4번에서 쓰는 도중에 실패하기", file -> writeThenReplace(file, true));
    }

    static void writeThenReplace(Path file, boolean fail) throws IOException {
        Path result = Files.createTempFile(file.getParent(), "result", ".txt");
        try {
            try (OutputStream out = Files.newOutputStream(result)) {
                stamp(file, out);
                if (fail) throw new IOException("쓰는 도중에 실패했습니다");
            }
            Files.move(result, file, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(result);
        }
    }
}
