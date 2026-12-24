package QuanLyDiemSinhVien;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class ReportExporter {
    public boolean exportReport(String filePath, StudentArrayList students, GradeService service) {
        if (filePath == null || filePath.isBlank() || service == null) {
            return false;
        }
        StudentArrayList safeStudents = students == null ? new StudentArrayList() : students;

        File file = new File(filePath);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            return false;
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        StudentArrayList warnings = service.filterWarnings(safeStudents);
        List<String> classes = service.getDistinctClasses(safeStudents);

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {

            writer.write("BÁO CÁO QUẢN LÝ ĐIỂM SINH VIÊN");
            writer.newLine();
            writer.write("Thời điểm xuất: " + timestamp);
            writer.newLine();
            writer.write("Tổng số sinh viên: " + safeStudents.size());
            writer.newLine();
            writer.write("Ngưỡng cảnh báo GPA: < " + String.format(Locale.US, "%.1f", GradeService.THRESHOLD));
            writer.newLine();
            writer.newLine();

            writer.write("1. DANH SÁCH SINH VIÊN");
            writer.newLine();
            if (safeStudents.size() == 0) {
                writer.write("  (Không có dữ liệu)");
                writer.newLine();
            } else {
                for (int i = 0; i < safeStudents.size(); i++) {
                    Student s = safeStudents.get(i);
                    if (s == null) continue;
                    writer.write("  - " + s);
                    writer.newLine();
                    for (Grade g : s.getGrades()) {
                        writer.write(String.format(
                                Locale.US,
                                "      * %s | TC=%d | Điểm=%.1f",
                                g.getCourseId(), g.getCredits(), g.getScore()
                        ));
                        writer.newLine();
                    }
                }
            }
            writer.newLine();

            writer.write("2. CẢNH BÁO HỌC VỤ (" + warnings.size() + ")");
            writer.newLine();
            if (warnings.size() == 0) {
                writer.write("  (Không có sinh viên bị cảnh báo)");
                writer.newLine();
            } else {
                for (int i = 0; i < warnings.size(); i++) {
                    Student s = warnings.get(i);
                    if (s == null) continue;
                    writer.write("  - " + s);
                    writer.newLine();
                }
            }
            writer.newLine();

            writer.write("3. THỐNG KÊ THEO LỚP");
            writer.newLine();
            if (classes.isEmpty()) {
                writer.write("  (Không có lớp)");
                writer.newLine();
            } else {
                for (String cls : classes) {
                    writer.write("  - " + service.classSummary(safeStudents, cls));
                    writer.newLine();
                }
            }

            writer.flush();
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
