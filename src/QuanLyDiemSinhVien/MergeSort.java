package QuanLyDiemSinhVien;

import java.util.Comparator;

/**
 * Cai dat thuat toan Merge Sort on dinh (Stable Merge Sort).
 * Do phuc tap thoi gian: O(n log n) trong moi truong hop.
 * Do phuc tap khong gian phu: O(n).
 */
public class MergeSort {

    /**
     * Sap xep tai cho danh sach sinh vien theo tieu chi truyen vao.
     *
     * @param list Danh sach sinh vien can sap xep
     * @param cmp  Bo so sanh dinh nghia tieu chi sap xep
     */
    public static void sort(StudentArrayList list, Comparator<Student> cmp) {
        if (list == null || list.size() < 2 || cmp == null) {
            return;
        }

        int n = list.size();
        Student[] a = new Student[n];
        for (int i = 0; i < n; i++) {
            a[i] = list.get(i);
        }
        Student[] tmp = new Student[n]; // Cap phat mang phu mot lan duy nhat

        mergeSort(a, tmp, 0, n - 1, cmp);

        for (int i = 0; i < n; i++) {
            list.set(i, a[i]);
        }
    }

    private static void mergeSort(Student[] a, Student[] tmp, int lo, int hi, Comparator<Student> cmp) {
        if (lo >= hi) {
            return;
        }

        int mid = (lo + hi) >>> 1; // Tranh tran so nguyen (integer overflow)
        mergeSort(a, tmp, lo, mid, cmp);
        mergeSort(a, tmp, mid + 1, hi, cmp);

        // Toi uu: neu 2 nua da dung thu tu thi bo qua buoc tron
        if (cmp.compare(a[mid], a[mid + 1]) <= 0) {
            return;
        }

        merge(a, tmp, lo, mid, hi, cmp);
    }

    private static void merge(Student[] a, Student[] tmp, int lo, int mid, int hi, Comparator<Student> cmp) {
        int i = lo;
        int j = mid + 1;
        int k = lo;

        while (i <= mid && j <= hi) {
            // Dung <= de dam bao tinh on dinh (giu nguyen thu tu khi bang nhau)
            if (cmp.compare(a[i], a[j]) <= 0) {
                tmp[k++] = a[i++];
            } else {
                tmp[k++] = a[j++];
            }
        }

        while (i <= mid) {
            tmp[k++] = a[i++];
        }
        while (j <= hi) {
            tmp[k++] = a[j++];
        }

        for (k = lo; k <= hi; k++) {
            a[k] = tmp[k];
        }
    }
}
