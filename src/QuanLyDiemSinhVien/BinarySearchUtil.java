package QuanLyDiemSinhVien;

public final class BinarySearchUtil {
    private BinarySearchUtil() {}

    public static <T extends Comparable<? super T>> int lowerBound(T[] a, T key) {
        int lo = 0, hi = a.length;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid].compareTo(key) < 0) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }

    public static <T extends Comparable<? super T>> int upperBound(T[] a, T key) {
        int lo = 0, hi = a.length;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid].compareTo(key) <= 0) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }

    public static <T extends Comparable<? super T>> int indexOf(T[] a, T key) {
        int i = lowerBound(a, key);
        return (i < a.length && a[i].compareTo(key) == 0) ? i : -1;
    }

    public static <T extends Comparable<? super T>> int lastIndexOf(T[] a, T key) {
        int i = upperBound(a, key) - 1;
        return (i >= 0 && a[i].compareTo(key) == 0) ? i : -1;
    }

    public static <T extends Comparable<? super T>> boolean contains(T[] a, T key) {
        return indexOf(a, key) != -1;
    }

    public static <T extends Comparable<? super T>> int count(T[] a, T key) {
        return upperBound(a, key) - lowerBound(a, key);
    }

    public static <T extends Comparable<? super T>> int countInRange(T[] a, T from, T to) {
        if (from.compareTo(to) > 0) return 0;
        return upperBound(a, to) - lowerBound(a, from);
    }

    public static int lowerBound(int[] a, int key) {
        int lo = 0, hi = a.length;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] < key) lo = mid + 1; else hi = mid;
        }
        return lo;
    }

    public static int upperBound(int[] a, int key) {
        int lo = 0, hi = a.length;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] <= key) lo = mid + 1; else hi = mid;
        }
        return lo;
    }

    public static int indexOf(int[] a, int key) {
        int i = lowerBound(a, key);
        return (i < a.length && a[i] == key) ? i : -1;
    }

    public static int lastIndexOf(int[] a, int key) {
        int i = upperBound(a, key) - 1;
        return (i >= 0 && a[i] == key) ? i : -1;
    }

    public static boolean contains(int[] a, int key) {
        return indexOf(a, key) != -1;
    }

    public static int count(int[] a, int key) {
        return upperBound(a, key) - lowerBound(a, key);
    }

    public static int countInRange(int[] a, int from, int to) {
        if (from > to) return 0;
        return upperBound(a, to) - lowerBound(a, from);
    }
}
