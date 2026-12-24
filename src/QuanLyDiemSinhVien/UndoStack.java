package QuanLyDiemSinhVien;

public class UndoStack {
    public static final class EditAction {
        private final String mssv;
        private final String courseId;
        private final double oldScore;
        private final double newScore;

        public EditAction(String mssv, String courseId, double oldScore, double newScore) {
            this.mssv = mssv;
            this.courseId = courseId;
            this.oldScore = oldScore;
            this.newScore = newScore;
        }

        public String getMssv() { return mssv; }
        public String getCourseId() { return courseId; }
        public double getOldScore() { return oldScore; }
        public double getNewScore() { return newScore; }
    }

    private EditAction[] data;
    private int top;

    public UndoStack() {
        this(16);
    }

    public UndoStack(int initialCapacity) {
        this.top = 0;
        if (initialCapacity < 1) {
            initialCapacity = 16;
        }
        this.data = new EditAction[initialCapacity];
    }

    public boolean isEmpty() {
        return top == 0;
    }

    public void push(EditAction action) {
        if (action == null) return;
        if (top == data.length) {
            grow();
        }
        data[top++] = action;
    }

    public EditAction pop() {
        if (top == 0) return null;
        EditAction action = data[--top];
        data[top] = null;
        return action;
    }

    private void grow() {
        EditAction[] next = new EditAction[data.length * 2];
        System.arraycopy(data, 0, next, 0, top);
        data = next;
    }
}
