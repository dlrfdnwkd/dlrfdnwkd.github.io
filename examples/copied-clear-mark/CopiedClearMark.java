import java.util.*;

/** 복사할 때 "지워라"라는 표시까지 따라가는 것을 보여 준다. 실행: java "-Dfile.encoding=UTF-8" examples/copied-clear-mark/CopiedClearMark.java */
public class CopiedClearMark {
    static class Doc implements Cloneable {
        int id;
        String title;
        String note;
        List<String> clearFields = new ArrayList<>();  // 저장할 때 비울 칸

        void setNote(String note) {
            this.note = note;
            if (note == null || note.isEmpty()) clearFields.add("note");
        }

        Doc copy(boolean resetMarks) {
            try {
                Doc copy = (Doc) super.clone();
                copy.id = 0;
                if (resetMarks) copy.clearFields = new ArrayList<>();
                return copy;
            } catch (CloneNotSupportedException e) {
                throw new AssertionError(e);
            }
        }
    }

    /** 값을 먼저 넣고, 비우라고 표시된 칸은 비운다. */
    static Map<String, String> save(Doc doc) {
        Map<String, String> row = new TreeMap<>();
        row.put("title", doc.title);
        row.put("note", doc.note);
        for (String field : doc.clearFields) row.put(field, null);
        return row;
    }

    static void run(String title, boolean resetMarks) {
        Doc old = new Doc();
        old.id = 1;
        old.title = "설명서";
        old.setNote("");                    // 예전 버전은 메모가 비어 있다

        Doc next = old.copy(resetMarks);
        next.setNote("그림을 바꿈");         // 새 버전에는 메모를 적는다

        System.out.println(title);
        System.out.println("   저장 직전 메모: " + next.note);
        System.out.println("   비울 칸: " + next.clearFields);
        System.out.println("   저장된 값: " + save(next));
        System.out.println("   같은 목록을 함께 쓰는가: " + (old.clearFields == next.clearFields));
    }

    public static void main(String[] args) {
        run("1. 그대로 복사", false);
        run("2. 복사할 때 표시 비우기", true);
    }
}
