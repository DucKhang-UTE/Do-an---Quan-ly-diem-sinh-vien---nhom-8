# ĐỒ ÁN CUỐI KỲ - QUẢN LÝ ĐIỂM SINH VIÊN

- **Môn học:** DASA230179 - Cấu trúc dữ liệu và giải thuật
- **Lớp:** DASA230179_01
- **Tên nhóm:** Nhóm 8
- **Tên đề tài:** Đề tài 14 - Quản lý điểm sinh viên

## 1. Thành viên tham gia

| STT | MSSV | Họ và tên | Vai trò / Phần phụ trách                                                                                                 |
|----|------|-----------|--------------------------------------------------------------------------------------------------------------------------|
| 1 | 25162051 | Nguyễn Thị Lan Hương | Sắp xếp trộn ổn định (`MergeSort`), xếp hạng (`Ranking`)                                                                 |
| 2 | 25162055 | Nguyễn Đức Khang | Hoàn tác sửa điểm (`UndoStack`), lọc cảnh báo học vụ, thống kê theo lớp, xuất báo cáo (`GradeService`, `ReportExporter`) |
| 3 | 25162128 | Bùi Minh Tuệ | Bảng băm tự cài đặt (`HashTableSV`)                                                                                      |
| 4 | 25162130 | Phạm Tuấn Tú | Tìm kiếm nhị phân (`BinarySearchUtil`), benchmark tìm kiếm (`BenchmarkRunner`)                                           |
| 5 | 25162135 | Nguyễn Mộng Tường Vi | Model (`Student`, `Grade`), đọc/ghi CSV (`CsvReader`), mảng động (`StudentArrayList`), luồng chính (`Main`)              |

## 2. Giới thiệu bài toán

Khoa quản lý điểm của hàng nghìn sinh viên qua nhiều môn cần thống kê và xếp hạng nhanh. Chương trình quản lý điểm sinh viên hỗ trợ:

### Chức năng bắt buộc
- Đọc dữ liệu sinh viên và điểm từ file CSV (`students.csv`, `grades.csv`), bỏ qua dòng lỗi mà không làm sập chương trình.
- Sắp xếp theo nhiều tiêu chí bằng **thuật toán sắp xếp trộn tự cài đặt (ổn định)**: MSSV, tên tiếng Việt, GPA giảm dần, lớp.
- Tìm sinh viên theo MSSV bằng **bảng băm tự cài đặt** hoặc **tìm kiếm nhị phân**.
- Thống kê theo lớp, xếp hạng GPA (đồng hạng kiểu 1, 2, 2, 4), lọc cảnh báo học vụ (có điểm và GPA < 5.0), xuất báo cáo.

### Chức năng nâng cao
- So sánh thời gian tìm kiếm giữa bảng băm và tìm kiếm nhị phân với bộ dữ liệu 100.000 sinh viên.
- Hoàn tác thao tác sửa điểm bằng ngăn xếp tự cài đặt (`UndoStack`).
- Thêm/xóa sinh viên, ghi dữ liệu ra CSV, xem danh sách phân trang.

## 3. Cấu trúc dữ liệu chính (tự cài đặt, không dùng lớp có sẵn của `java.util`)

- `StudentArrayList`: Mảng động chứa danh sách sinh viên; tự mở rộng gấp đôi khi đầy.
- `HashTableSV`: Bảng băm tra cứu sinh viên theo MSSV.
- `MergeSort`: Sắp xếp trộn tại chỗ, ổn định, nhận `Comparator<Student>`.
- `BinarySearchUtil`: Tìm kiếm nhị phân theo MSSV trên danh sách đã sắp xếp.
- `UndoStack`: Ngăn xếp lưu lịch sử sửa điểm để hoàn tác.

Các phần phụ trợ (như `ArrayList<Grade>` trong một sinh viên, `HashMap` tạm khi nạp CSV, `Comparator`, `Collator`) được dùng từ thư viện chuẩn theo quy định.

## 4. Cấu trúc thư mục
```test
StudentGrade
├── README.md
├── AI_LOG.md
├── bench/
│   └── search_results.csv
├── data/
│   ├── students.csv
│   ├── grades.csv
│   ├── bad_students.csv
│   └── bad_grades.csv
├── report/
│   ├── BaoCao_QuanLyDiemSinhVien_Nhom8_LopDASA230179_01.docx
│   └── Slide_BaoCao_Nhom8_LopDASA230179_01.pptx
└── src/
    └── BaoCaoQuanLyDiemSinhVien/
        ├── BenchmarkRunner.java
        ├── BinarySearchUtil.java
        ├── CsvReader.java
        ├── Grade.java
        ├── GradeService.java
        ├── HashTableSV.java
        ├── Main.java
        ├── MergeSort.java
        ├── Ranking.java
        ├── ReportExporter.java
        ├── Student.java
        ├── StudentArrayList.java
        └── UndoStack.java
```
## 5. Hướng dẫn biên dịch và chạy

**Yêu cầu:** JDK 17 trở lên.

Mở terminal tại thư mục gốc của dự án (`StudentGrade`) và chạy các lệnh sau:


1. **Thiết lập hiển thị tiếng Việt (trên Windows):**
   * Nếu dùng **PowerShell** (mặc định trên VS Code):
     ```powershell
     chcp 65001
     [Console]::OutputEncoding = [System.Text.Encoding]::UTF8
     ```
   * Nếu dùng **Command Prompt (CMD)**:
     ```cmd
     chcp 65001
     ```
2. **Biên dịch toàn bộ mã nguồn:**
   ```bash
   javac -encoding UTF-8 -d out src/QuanLyDiemSinhVien/*.java
   ```
3. **Chạy chương trình chính:**
   ```bash
   java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out QuanLyDiemSinhVien.Main
   ```
4. **Chạy đo thực nghiệm hiệu năng tìm kiếm (xuất kết quả ra `bench/search_results.csv`):**
   ```bash
   java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out QuanLyDiemSinhVien.BenchmarkRunner
