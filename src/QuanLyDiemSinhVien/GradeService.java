package QuanLyDiemSinhVien;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

public class GradeService {
    public static final double THRESHOLD = 5.0;
    private final UndoStack undoStack = new UndoStack();

    public boolean isValidScore(double score) {
        return !Double.isNaN(score) && !Double.isInfinite(score) && score >= 0.0 && score <= 10.0;
    }

    public double round1(double score) {
        return Math.round(score * 10.0) / 10.0;
    }

    public boolean editScore(Student s, String courseId, double newScore) {
        if (s == null || courseId == null || !isValidScore(newScore)) {
            return false;
        }
        double rounded = round1(newScore);
        double old;
        try {
            Double prev = s.updateScore(courseId, rounded);
            if (prev == null) {
                return false; // không có môn này
            }
            old = prev;
        } catch (IllegalArgumentException e) {
            return false;
        }
        undoStack.push(new UndoStack.EditAction(s.getId(), courseId, old, rounded));
        return true;
    }

    public UndoStack.EditAction undoLastEdit(StudentArrayList students) {
        UndoStack.EditAction action = undoStack.pop();
        if (action == null || students == null) {
            return null;
        }
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            if (s != null && s.getId().equals(action.getMssv())) {
                try {
                    s.updateScore(action.getCourseId(), action.getOldScore());
                } catch (IllegalArgumentException ignored) {
                }
                break;
            }
        }
        return action;
    }

    public StudentArrayList filterWarnings(StudentArrayList students) {
        StudentArrayList result = new StudentArrayList();
        if (students == null) {
            return result;
        }
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            if (s != null && s.hasGrades() && s.getGpa() < THRESHOLD) {
                result.add(s);
            }
        }
        return result;
    }

    public ArrayList<String> getDistinctClasses(StudentArrayList students) {
        ArrayList<String> classes = new ArrayList<>();
        if (students == null) {
            return classes;
        }
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            if (s == null) continue;
            String className = s.getClassName();
            if (className != null && !className.isBlank() && !classes.contains(className)) {
                classes.add(className);
            }
        }
        Collections.sort(classes);
        return classes;
    }

    public String classSummary(StudentArrayList students, String className) {
        String targetClass = className == null ? "" : className.trim();
        int total = 0;
        int graded = 0;
        int warnings = 0;
        double sumGpa = 0.0;
        double minGpa = Double.POSITIVE_INFINITY;
        double maxGpa = Double.NEGATIVE_INFINITY;

        int b0 = 0; // < 5.0
        int b1 = 0; // 5.0 - 6.9
        int b2 = 0; // 7.0 - 8.4
        int b3 = 0; // >= 8.5

        if (students != null) {
            for (int i = 0; i < students.size(); i++) {
                Student s = students.get(i);
                if (s == null || !targetClass.equals(s.getClassName())) continue;
                total++;
                if (s.hasGrades()) {
                    graded++;
                    double gpa = s.getGpa();
                    sumGpa += gpa;
                    if (gpa < minGpa) minGpa = gpa;
                    if (gpa > maxGpa) maxGpa = gpa;
                    if (gpa < THRESHOLD) warnings++;

                    if (gpa < 5.0) b0++;
                    else if (gpa < 7.0) b1++;
                    else if (gpa < 8.5) b2++;
                    else b3++;
                }
            }
        }

        double avgGpa = graded == 0 ? 0.0 : sumGpa / graded;
        String minStr = graded == 0 ? "N/A" : String.format(Locale.US, "%.4f", minGpa);
        String maxStr = graded == 0 ? "N/A" : String.format(Locale.US, "%.4f", maxGpa);

        return String.format(
                Locale.US,
                "Lớp %s | Số SV: %d | Đã có điểm: %d | GPA TB: %.4f | Min: %s | Max: %s | Cảnh báo: %d | Phân bố [<5:%d, 5-6.9:%d, 7-8.4:%d, >=8.5:%d]",
                targetClass, total, graded, avgGpa, minStr, maxStr, warnings, b0, b1, b2, b3
        );
    }
}
