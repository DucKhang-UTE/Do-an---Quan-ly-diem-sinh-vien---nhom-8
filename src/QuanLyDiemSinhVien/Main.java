package QuanLyDiemSinhVien;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;
import java.util.Scanner;

public class Main {
    private static final String DEFAULT_STUDENTS_CSV = "data/students.csv";
    private static final String DEFAULT_GRADES_CSV = "data/grades.csv";

    public static void main(String[] args) {
        try {
            System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
            System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));
        } catch (Exception ignored) {
        }

        StudentArrayList students = loadInitialStudents();
        HashTableSV<Student> hashTable = new HashTableSV<>();
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            if (s != null) {
                hashTable.put(s.getId(), s);
            }
        }

        GradeService gradeService = new GradeService();
        ReportExporter exporter = new ReportExporter();

        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        boolean running = true;

        while (running) {
            printMenu(students.size(), hashTable.size());
            System.out.print("Chọn chức năng: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> printStudents(students);
                case "2" -> searchById(scanner, hashTable);
                case "3" -> addOrUpdateStudent(scanner, students, hashTable);
                case "4" -> addGradeToStudent(scanner, hashTable);
                case "5" -> editScore(scanner, hashTable, gradeService);
                case "6" -> undoLastEdit(students, hashTable, gradeService);
                case "7" -> showWarnings(students, gradeService);
                case "8" -> showClassSummary(scanner, students, gradeService);
                case "9" -> showRankingWithMergeSort(students);
                case "10" -> exportReportMenu(scanner, students, gradeService, exporter);
                case "11" -> saveCsvMenu(scanner, students);
                case "12" -> runIntegrationDemo(students, gradeService, exporter);
                case "13" -> sortMenu(scanner, students);
                case "0" -> {
                    running = false;
                    System.out.println("Đã thoát chương trình.");
                }
                default -> System.out.println("Lựa chọn không hợp lệ.");
            }
        }
        scanner.close();
    }

    private static StudentArrayList loadInitialStudents() {
        try {
            StudentArrayList loaded = CsvReader.docFile(DEFAULT_STUDENTS_CSV, DEFAULT_GRADES_CSV);
            System.out.println("Đã nạp " + loaded.size() + " sinh viên từ CSV.");
            return loaded;
        } catch (IOException e) {
            System.out.println("Không đọc được CSV (" + e.getMessage() + "), dùng dữ liệu mẫu.");
            return seedSampleStudents();
        }
    }

    private static void printMenu(int listCount, int tableCount) {
        System.out.println("\n=== QUẢN LÝ ĐIỂM SINH VIÊN (StudentArrayList=" + listCount + ", HashTableSV=" + tableCount + ") ===");
        System.out.println("1. Xem danh sách sinh viên");
        System.out.println("2. Tìm sinh viên theo MSSV (HashTableSV)");
        System.out.println("3. Thêm/cập nhật sinh viên (đồng bộ List & HashTableSV)");
        System.out.println("4. Thêm điểm môn cho sinh viên");
        System.out.println("5. Sửa điểm môn (có lưu UndoStack)");
        System.out.println("6. Hoàn tác lần sửa điểm gần nhất (Undo)");
        System.out.println("7. Lọc cảnh báo học vụ");
        System.out.println("8. Thống kê theo lớp");
        System.out.println("9. Xếp hạng theo GPA (MergeSort + Ranking)");
        System.out.println("10. Xuất báo cáo ra file UTF-8");
        System.out.println("11. Lưu danh sách ra CSV");
        System.out.println("12. Chạy kịch bản kiểm thử tích hợp nhanh");
        System.out.println("13. Sắp xếp danh sách theo tiêu chí (MergeSort)");
        System.out.println("0. Thoát");
    }

    private static void printStudents(StudentArrayList students) {
        if (students.size() == 0) {
            System.out.println("Danh sách rỗng.");
            return;
        }
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            if (s == null) continue;
            System.out.println(" - " + s);
            for (Grade g : s.getGrades()) {
                System.out.printf(Locale.US, "     * %s | TC=%d | Điểm=%.1f%n",
                        g.getCourseId(), g.getCredits(), g.getScore());
            }
        }
    }

    private static void searchById(Scanner scanner, HashTableSV<Student> hashTable) {
        System.out.print("Nhập MSSV: ");
        String mssv = scanner.nextLine().trim();
        Student s = hashTable.get(mssv);
        System.out.println(s == null ? "Không tìm thấy sinh viên." : "Tìm thấy: " + s);
    }

    private static void addOrUpdateStudent(Scanner scanner, StudentArrayList students, HashTableSV<Student> hashTable) {
        System.out.print("MSSV: ");
        String id = scanner.nextLine().trim();
        System.out.print("Họ tên: ");
        String name = scanner.nextLine().trim();
        System.out.print("Lớp: ");
        String className = scanner.nextLine().trim();

        try {
            Student old = hashTable.get(id);
            if (old != null) {
                old.setName(name);
                old.setClassName(className);
                System.out.println("Đã cập nhật thông tin sinh viên " + id + ".");
            } else {
                Student s = new Student(id, name, className);
                students.add(s);
                hashTable.put(s.getId(), s);
                System.out.println("Đã thêm sinh viên mới.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }

    private static void addGradeToStudent(Scanner scanner, HashTableSV<Student> hashTable) {
        System.out.print("MSSV: ");
        String mssv = scanner.nextLine().trim();
        Student s = hashTable.get(mssv);
        if (s == null) {
            System.out.println("Không tìm thấy sinh viên.");
            return;
        }
        try {
            System.out.print("Mã môn: ");
            String courseId = scanner.nextLine().trim();
            System.out.print("Số tín chỉ: ");
            int credits = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Điểm (0-10): ");
            double score = Double.parseDouble(scanner.nextLine().trim());
            s.addGrade(new Grade(courseId, credits, score));
            System.out.println("Đã thêm điểm.");
        } catch (Exception e) {
            System.out.println("Không thể thêm điểm: " + e.getMessage());
        }
    }

    private static void editScore(Scanner scanner, HashTableSV<Student> hashTable, GradeService service) {
        System.out.print("MSSV: ");
        String mssv = scanner.nextLine().trim();
        Student s = hashTable.get(mssv);
        if (s == null) {
            System.out.println("Không tìm thấy sinh viên.");
            return;
        }
        System.out.print("Mã môn: ");
        String courseId = scanner.nextLine().trim();
        double newScore;
        try {
            System.out.print("Điểm mới: ");
            newScore = Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Điểm không hợp lệ.");
            return;
        }

        boolean ok = service.editScore(s, courseId, newScore);
        System.out.println(ok ? "Sửa điểm thành công. GPA mới: " + s.getGpa() : "Sửa điểm thất bại.");
    }

    private static void undoLastEdit(StudentArrayList students, HashTableSV<Student> hashTable, GradeService service) {
        UndoStack.EditAction undone = service.undoLastEdit(students);
        if (undone == null) {
            System.out.println("Không còn thao tác nào để hoàn tác.");
            return;
        }
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            if (s != null && s.getId().equals(undone.getMssv())) {
                hashTable.put(s.getId(), s);
                break;
            }
        }
        System.out.printf(Locale.US, "Đã hoàn tác %s | môn %s: %.1f -> %.1f%n",
                undone.getMssv(), undone.getCourseId(), undone.getNewScore(), undone.getOldScore());
    }

    private static void showWarnings(StudentArrayList students, GradeService service) {
        StudentArrayList warnings = service.filterWarnings(students);
        System.out.println("Số SV cảnh báo (< " + GradeService.THRESHOLD + "): " + warnings.size());
        for (int i = 0; i < warnings.size(); i++) {
            System.out.println(" - " + warnings.get(i));
        }
    }

    private static void showClassSummary(Scanner scanner, StudentArrayList students, GradeService service) {
        ArrayList<String> classes = service.getDistinctClasses(students);
        if (classes.isEmpty()) {
            System.out.println("Chưa có lớp nào.");
            return;
        }
        System.out.println("Các lớp hiện có: " + classes);
        System.out.print("Nhập tên lớp (Enter để in tất cả): ");
        String cls = scanner.nextLine().trim();
        if (cls.isEmpty()) {
            for (String c : classes) {
                System.out.println(" - " + service.classSummary(students, c));
            }
        } else {
            System.out.println(" - " + service.classSummary(students, cls));
        }
    }

    private static StudentArrayList copyList(StudentArrayList src) {
        StudentArrayList copy = new StudentArrayList();
        for (int i = 0; i < src.size(); i++) {
            copy.add(src.get(i));
        }
        return copy;
    }

    private static void showRankingWithMergeSort(StudentArrayList students) {
        StudentArrayList sorted = copyList(students);
        Comparator<Student> byGpaDescThenId = Comparator
                .comparingDouble(Student::getGpa).reversed()
                .thenComparing(Student::getId);
        MergeSort.sort(sorted, byGpaDescThenId);
        int[] ranks = Ranking.rank(sorted);

        System.out.println("Xếp hạng theo GPA:");
        for (int i = 0; i < sorted.size(); i++) {
            System.out.println(" Hạng " + ranks[i] + ": " + sorted.get(i));
        }
    }

    private static void sortMenu(Scanner scanner, StudentArrayList students) {
        System.out.println("1. MSSV  2. Tên  3. Lớp rồi tên  4. GPA giảm dần");
        System.out.print("Chọn tiêu chí: ");
        Comparator<Student> cmp;
        switch (scanner.nextLine().trim()) {
            case "1" -> cmp = Student.THEO_MSSV;
            case "2" -> cmp = Student.THEO_TEN;
            case "3" -> cmp = Student.THEO_LOP_TEN;
            case "4" -> cmp = Student.THEO_GPA_GIAM_DAN;
            default -> {
                System.out.println("Lựa chọn không hợp lệ.");
                return;
            }
        }
        StudentArrayList sorted = copyList(students);
        MergeSort.sort(sorted, cmp);
        for (int i = 0; i < sorted.size(); i++) {
            System.out.println(" - " + sorted.get(i));
        }
    }

    private static void exportReportMenu(Scanner scanner, StudentArrayList students, GradeService service, ReportExporter exporter) {
        System.out.print("Đường dẫn file (mặc định reports/bao_cao.txt): ");
        String path = scanner.nextLine().trim();
        if (path.isEmpty()) path = "reports/bao_cao.txt";
        boolean ok = exporter.exportReport(path, students, service);
        System.out.println(ok ? "Đã xuất báo cáo tới " + path : "Xuất báo cáo thất bại.");
    }

    private static void saveCsvMenu(Scanner scanner, StudentArrayList students) {
        System.out.print("File SV (mặc định " + DEFAULT_STUDENTS_CSV + "): ");
        String sPath = scanner.nextLine().trim();
        if (sPath.isEmpty()) sPath = DEFAULT_STUDENTS_CSV;
        System.out.print("File điểm (mặc định " + DEFAULT_GRADES_CSV + "): ");
        String gPath = scanner.nextLine().trim();
        if (gPath.isEmpty()) gPath = DEFAULT_GRADES_CSV;
        try {
            int n = CsvReader.ghiFile(sPath, gPath, students);
            System.out.println("Đã lưu " + n + " sinh viên.");
        } catch (IOException e) {
            System.out.println("Lỗi ghi CSV: " + e.getMessage());
        }
    }

    private static void runIntegrationDemo(StudentArrayList students, GradeService service, ReportExporter exporter) {
        System.out.println("--- Kiểm thử tích hợp ---");
        Student sv1 = null;
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            if (s != null && s.hasGrades()) {
                sv1 = s;
                break;
            }
        }
        if (sv1 != null && !sv1.getGrades().isEmpty()) {
            String course = sv1.getGrades().get(0).getCourseId();
            System.out.println("Sửa điểm ngoài khoảng: " + service.editScore(sv1, course, 15.0));
            System.out.println("Sửa điểm hợp lệ: " + service.editScore(sv1, course, 4.0));
            System.out.println("Undo vừa sửa: " + (service.undoLastEdit(students) != null));
        }
        showWarnings(students, service);
        boolean exported = exporter.exportReport("reports/bao_cao_demo.txt", students, service);
        System.out.println("Xuất demo: " + exported);
    }

    private static StudentArrayList seedSampleStudents() {
        StudentArrayList list = new StudentArrayList();

        Student s1 = new Student("25000009", "Trần Minh Quân", "25CNTT1");
        s1.addGrade(new Grade("CTDL", 4, 8.0));
        s1.addGrade(new Grade("CSDL", 3, 7.5));
        list.add(s1);

        Student s2 = new Student("250000010", "Lê Thu Hà", "25CNTT1");
        s2.addGrade(new Grade("CTDL", 4, 4.2));
        list.add(s2);

        Student s3 = new Student("250000011", "Nguyễn Văn Mạnh", "25CNTT2");
        s3.addGrade(new Grade("CTDL", 4, 9.0));
        list.add(s3);

        Student s4 = new Student("250000012", "Phạm Lan Chi", "25CNTT2");
        list.add(s4);

        return list;
    }
}