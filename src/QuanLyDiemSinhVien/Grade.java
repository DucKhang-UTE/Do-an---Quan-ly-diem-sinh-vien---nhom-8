package QuanLyDiemSinhVien;

import java.util.Locale;

/**
 * Điểm MỘT môn của một sinh viên: mã môn, số tín chỉ, điểm hệ 10 (làm tròn 1 chữ số thập phân).
 * Điểm được lưu dưới dạng SỐ NGUYÊN "tenths" (điểm x 10, ví dụ 8.5 -> 85) để tính GPA chính xác tuyệt đối.
 */
public class Grade {
    private final String courseId;
    private final int credits;
    private int tenths;

    public Grade(String courseId, int credits, double score) {
        if (courseId == null || courseId.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã môn không được rỗng");
        }
        if (credits <= 0) {
            throw new IllegalArgumentException("Số tín chỉ phải > 0");
        }
        this.courseId = courseId.trim();
        this.credits = credits;
        this.tenths = toTenths(score);
    }

    public String getCourseId() { return courseId; }

    public int getCredits() { return credits; }

    /** Điểm dạng số thực, ví dụ 8.5. */
    public double getScore() { return tenths / 10.0; }

    /** Điểm x 10 dạng số nguyên (8.5 -> 85), dùng để tính GPA. */
    public int getTenths() { return tenths; }

    /** Đổi điểm. Kiểm tra TRƯỚC khi gán nên nếu điểm mới sai thì điểm cũ vẫn nguyên vẹn. */
    public void setScore(double score) { this.tenths = toTenths(score); }

    /** Một chỗ duy nhất kiểm tra và làm tròn điểm: khoảng [0, 10], làm tròn 1 chữ số thập phân. */
    private static int toTenths(double score) {
        if (Double.isNaN(score) || score < 0.0 || score > 10.0) {
            throw new IllegalArgumentException("Điểm phải trong [0, 10]: " + score);
        }
        return (int) Math.round(score * 10);
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s(%dTC)=%.1f", courseId, credits, getScore());
    }
}
