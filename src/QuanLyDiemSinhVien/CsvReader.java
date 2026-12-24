package QuanLyDiemSinhVien;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Đọc/ghi CSV theo quy ước của nhóm (UTF-8, dòng đầu là tiêu đề, cột cách nhau dấu phẩy).
 *   students.csv: MSSV,HoTen,Lop
 *   grades.csv:   MSSV,MaMon,SoTinChi,Diem
 * Dòng lỗi không làm sập chương trình: in cảnh báo ra stderr rồi bỏ qua.
 */
public class CsvReader {
    private static final String HEADER_STUDENTS = "MSSV,HoTen,Lop";
    private static final String HEADER_GRADES = "MSSV,MaMon,SoTinChi,Diem";

    @FunctionalInterface
    private interface XuLyDong {
        void xuLy(int soDong, String dong);
    }

    /** Nạp danh sách sinh viên (StudentArrayList) cùng điểm từ hai file CSV. */
    public static StudentArrayList docFile(String studentsPath, String gradesPath) throws IOException {
        StudentArrayList list = new StudentArrayList();
        HashMap<String, Student> theoMssv = new HashMap<>();
        int[] boQua = {0};

        duyetDong(studentsPath, (n, dong) -> {
            String[] p = dong.split(",", -1);
            String mssv = p.length == 3 ? p[0].trim() : "";
            if (mssv.isEmpty()) {
                canhBao("students", n, dong, "sai số cột hoặc thiếu MSSV");
                boQua[0]++;
                return;
            }
            if (theoMssv.containsKey(mssv)) {
                canhBao("students", n, dong, "trùng MSSV");
                boQua[0]++;
                return;
            }
            try {
                Student sv = new Student(mssv, p[1].trim(), p[2].trim());
                list.add(sv);
                theoMssv.put(mssv, sv);
            } catch (IllegalArgumentException e) {
                canhBao("students", n, dong, e.getMessage());
                boQua[0]++;
            }
        });

        duyetDong(gradesPath, (n, dong) -> {
            String[] p = dong.split(",", -1);
            if (p.length != 4) {
                canhBao("grades", n, dong, "sai số cột");
                boQua[0]++;
                return;
            }
            Student sv = theoMssv.get(p[0].trim());
            if (sv == null) {
                canhBao("grades", n, dong, "MSSV không tồn tại");
                boQua[0]++;
                return;
            }
            try {
                String courseId = p[1].trim();
                int credits = Integer.parseInt(p[2].trim());
                double score = Double.parseDouble(p[3].trim());
                sv.addGrade(new Grade(courseId, credits, score));
            } catch (IllegalArgumentException e) {
                String lyDo = (e instanceof NumberFormatException)
                        ? "điểm hoặc tín chỉ không phải số"
                        : e.getMessage();
                canhBao("grades", n, dong, lyDo);
                boQua[0]++;
            }
        });

        if (boQua[0] > 0) {
            System.err.println("Tổng số dòng bị bỏ qua: " + boQua[0]);
        }
        return list;
    }

    /** Ghi StudentArrayList ra hai file CSV. Trả về số sinh viên đã ghi. */
    public static int ghiFile(String studentsPath, String gradesPath, StudentArrayList list) throws IOException {
        if (list == null) {
            throw new IllegalArgumentException("Danh sách null");
        }
        kiemTraDuongDan(studentsPath, gradesPath);

        int dem = 0;
        try (PrintWriter sw = moFile(studentsPath); PrintWriter gw = moFile(gradesPath)) {
            sw.println(HEADER_STUDENTS);
            gw.println(HEADER_GRADES);
            for (int i = 0; i < list.size(); i++) {
                Student sv = list.get(i);
                if (sv == null) continue;
                dem += ghiMotSinhVien(sw, gw, sv);
            }
            kiemTraLoiGhi(sw, gw);
        }
        return dem;
    }

    /** Tương thích ngược: trả về ArrayList<Student> nếu nơi gọi cũ chưa đổi. */
    @Deprecated
    public static ArrayList<Student> docDanhSach(String studentsPath, String gradesPath) throws IOException {
        StudentArrayList raw = docFile(studentsPath, gradesPath);
        ArrayList<Student> res = new ArrayList<>(raw.size());
        for (int i = 0; i < raw.size(); i++) {
            res.add(raw.get(i));
        }
        return res;
    }

    /** Tương thích ngược: ghi List<Student> ra hai file CSV. */
    @Deprecated
    public static int ghiDanhSach(String studentsPath, String gradesPath, List<Student> list) throws IOException {
        if (list == null) {
            throw new IllegalArgumentException("Danh sách null");
        }
        kiemTraDuongDan(studentsPath, gradesPath);

        int dem = 0;
        try (PrintWriter sw = moFile(studentsPath); PrintWriter gw = moFile(gradesPath)) {
            sw.println(HEADER_STUDENTS);
            gw.println(HEADER_GRADES);
            for (Student sv : list) {
                if (sv == null) continue;
                dem += ghiMotSinhVien(sw, gw, sv);
            }
            kiemTraLoiGhi(sw, gw);
        }
        return dem;
    }

    private static int ghiMotSinhVien(PrintWriter sw, PrintWriter gw, Student sv) {
        String id = lamSach(sv.getId());
        String name = lamSach(sv.getName());
        String className = lamSach(sv.getClassName());
        sw.println(id + "," + name + "," + className);
        for (Grade g : sv.getGrades()) {
            if (g == null) continue;
            gw.println(id + "," + lamSach(g.getCourseId()) + "," + g.getCredits() + "," + g.getScore());
        }
        return 1;
    }

    private static void kiemTraDuongDan(String studentsPath, String gradesPath) throws IOException {
        if (studentsPath == null || studentsPath.isBlank() || gradesPath == null || gradesPath.isBlank()) {
            throw new IOException("Đường dẫn CSV không hợp lệ");
        }
    }

    private static void kiemTraLoiGhi(PrintWriter sw, PrintWriter gw) throws IOException {
        if (sw.checkError() || gw.checkError()) {
            throw new IOException("Lỗi ghi file CSV");
        }
    }

    private static void duyetDong(String path, XuLyDong xuLy) throws IOException {
        if (path == null || path.isBlank()) {
            throw new IOException("Đường dẫn CSV không hợp lệ");
        }
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(path), StandardCharsets.UTF_8))) {
            String dong;
            int soDong = 0;
            boolean daGapDongDau = false;
            while ((dong = br.readLine()) != null) {
                soDong++;
                if (soDong == 1 && dong.startsWith("\uFEFF")) {
                    dong = dong.substring(1);
                }
                if (dong.trim().isEmpty()) continue;
                if (!daGapDongDau) {
                    daGapDongDau = true;
                    if (laDongTieuDe(dong)) continue;
                }
                xuLy.xuLy(soDong, dong);
            }
        }
    }

    private static boolean laDongTieuDe(String dong) {
        return dong.split(",", -1)[0].trim().equalsIgnoreCase("MSSV");
    }

    private static void canhBao(String file, int soDong, String dong, String lyDo) {
        System.err.println("[CẢNH BÁO " + file + "] bỏ qua dòng " + soDong + " \"" + dong + "\": " + lyDo);
    }

    private static PrintWriter moFile(String path) throws IOException {
        File f = new File(path);
        File parent = f.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Không tạo được thư mục: " + parent.getPath());
        }
        return new PrintWriter(new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8));
    }

    private static String lamSach(String s) {
        if (s == null) return "";
        return s.replace(',', ' ').replace('\r', ' ').replace('\n', ' ').trim();
    }
}
