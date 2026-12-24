package QuanLyDiemSinhVien;

/**
 * Tinh thu hang sinh vien dua tren danh sach da sap xep giam dan theo GPA.
 */
public class Ranking {

    /**
     * Xep hang theo kieu dong hang chuan (vi du: 1, 2, 2, 4).
     *
     * @param sorted Danh sach sinh vien DA duoc sap xep theo GPA giam dan
     * @return Mang so nguyen chua thu hang tuong ung voi tung sinh vien trong danh sach
     */
    public static int[] rank(StudentArrayList sorted) {
        if (sorted == null) {
            return new int[0];
        }

        int[] r = new int[sorted.size()];
        for (int i = 0; i < r.length; i++) {
            boolean tie = i > 0
                    && Math.abs(sorted.get(i).getGpa() - sorted.get(i - 1).getGpa()) < 1e-9;
            r[i] = tie ? r[i - 1] : i + 1;
        }
        return r;
    }
}
