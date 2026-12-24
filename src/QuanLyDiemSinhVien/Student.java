package QuanLyDiemSinhVien;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;

public class Student {
    private static final Collator VI_COLLATOR = Collator.getInstance(Locale.forLanguageTag("vi-VN"));

    public static final Comparator<Student> THEO_MSSV =
            Comparator.comparing(Student::getId);

    public static final Comparator<Student> THEO_TEN =
            (a, b) -> {
                int c = VI_COLLATOR.compare(extractFirstName(a.getName()), extractFirstName(b.getName()));
                if (c != 0) return c;
                c = VI_COLLATOR.compare(a.getName(), b.getName());
                return c != 0 ? c : a.getId().compareTo(b.getId());
            };

    public static final Comparator<Student> THEO_LOP_TEN =
            Comparator.comparing(Student::getClassName).thenComparing(THEO_TEN);

    public static final Comparator<Student> THEO_GPA_GIAM_DAN =
            Comparator.comparingDouble(Student::getGpa).reversed().thenComparing(THEO_MSSV);

    private final String id;
    private String name;
    private String className;
    private final ArrayList<Grade> grades = new ArrayList<>();

    public Student(String id, String name, String className) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("MSSV không được rỗng");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Họ tên không được rỗng");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.className = className == null ? "" : className.trim();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getClassName() { return className; }
    public ArrayList<Grade> getGrades() { return grades; }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Họ tên không được rỗng");
        }
        this.name = name.trim();
    }

    public void setClassName(String className) {
        this.className = className == null ? "" : className.trim();
    }

    /** Thêm điểm một môn. Mỗi môn chỉ có MỘT điểm: trùng mã môn thì báo lỗi (muốn đổi điểm hãy dùng sửa điểm, có hoàn tác). */
    public void addGrade(Grade g) {
        if (g == null) throw new IllegalArgumentException("Grade null");
        for (Grade cu : grades) {
            if (cu.getCourseId().equalsIgnoreCase(g.getCourseId())) {
                throw new IllegalArgumentException("Trùng môn " + g.getCourseId() + " của sinh viên " + id
                        + " (muốn đổi điểm hãy dùng chức năng sửa điểm)");
            }
        }
        grades.add(g);
    }

    public Double updateScore(String courseId, double newScore) {
        if (courseId == null) return null;
        for (Grade g : grades) {
            if (g.getCourseId().equalsIgnoreCase(courseId.trim())) {
                double old = g.getScore();
                g.setScore(newScore);
                return old;
            }
        }
        return null;
    }

    public boolean hasGrades() {
        return !grades.isEmpty();
    }

    public double getGpa() {
        if (grades.isEmpty()) return 0.0;
        long totalWeightedTenths = 0;
        int totalCredits = 0;
        for (Grade g : grades) {
            totalWeightedTenths += (long) g.getTenths() * g.getCredits();
            totalCredits += g.getCredits();
        }
        // Chia MỘT lần (tử và mẫu đều là số nguyên chính xác) nên GPA bằng nhau về toán học luôn ra đúng cùng một số double
        return totalCredits == 0 ? 0.0 : totalWeightedTenths / (10.0 * totalCredits);
    }

    private static String extractFirstName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) return "";
        String[] parts = fullName.trim().split("\\s+");
        return parts[parts.length - 1];
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s | %s | Lớp: %s | GPA: %.2f",
                id, name, className, getGpa());
    }
}
