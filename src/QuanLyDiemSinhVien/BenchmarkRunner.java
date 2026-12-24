package QuanLyDiemSinhVien;

import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class BenchmarkRunner {
    static final int[] SIZES = {1_000, 10_000, 100_000};
    static final int RUNS = 5;
    static final int QUERIES_FAST = 100_000;
    static final int QUERIES_SEQ = 1_000;
    static final double MISS_RATE = 0.10;
    static long sink = 0;

    interface Task { long run(); }

    static long[] measure(Task t) {
         for (int i = 0; i < RUNS; i++) sink += t.run();
        long[] ns = new long[RUNS];
        long result = 0;
        for (int i = 0; i < RUNS; i++) {
            long s = System.nanoTime();
            result = t.run();
            ns[i] = System.nanoTime() - s;
        }
        sink += result;
        Arrays.sort(ns);
        return new long[]{ns[RUNS / 2], result};
    }

    static String[] generateIds(int n, long seed) {
        Random rnd = new Random(seed);
        String[] ids = new String[n];
        for (int i = 0; i < n; i++) ids[i] = String.format("%02d%06d", 21 + rnd.nextInt(4), i + 1);
        for (int i = n - 1; i > 0; i--) {
            int j = rnd.nextInt(i + 1);
            String t = ids[i]; ids[i] = ids[j]; ids[j] = t;
        }
        return ids;
    }

    static int linearIndexOf(String[] a, String key) {
        for (int i = 0; i < a.length; i++) if (a[i].equals(key)) return i;
        return -1;
    }

    static String row(int n, String method, int queries, long totalNs) {
        return String.format(Locale.US, "%d,%s,%d,%.3f,%.1f", n, method, queries, totalNs / 1e6, (double) totalNs / queries);
    }

    static ArrayList<String> bench(int n) {
        ArrayList<String> rows = new ArrayList<>();
        final String[] ids = generateIds(n, 42);

        Random rnd = new Random(1);
        final String[] q = new String[QUERIES_FAST];
        for (int i = 0; i < q.length; i++)
            q[i] = rnd.nextDouble() < MISS_RATE ? String.format("99%06d", rnd.nextInt(1_000_000)) : ids[rnd.nextInt(n)];

        long[] seq = measure(() -> { long f = 0; for (int i = 0; i < QUERIES_SEQ; i++) if (linearIndexOf(ids, q[i]) >= 0) f++; return f; });
        rows.add(row(n, "tuan_tu", QUERIES_SEQ, seq[0]));

        final String[][] holder = new String[1][];
        long[] prep = measure(() -> { String[] c = ids.clone(); Arrays.sort(c); holder[0] = c; return c.length; });
        rows.add(row(n, "nhi_phan_chuan_bi_sort", 1, prep[0]));
        final String[] sorted = holder[0];
        long[] bin = measure(() -> { long f = 0; for (String id : q) if (BinarySearchUtil.indexOf(sorted, id) >= 0) f++; return f; });
        rows.add(row(n, "nhi_phan_tu_cai_dat", q.length, bin[0]));
        long[] jbin = measure(() -> { long f = 0; for (String id : q) if (Arrays.binarySearch(sorted, id) >= 0) f++; return f; });
        rows.add(row(n, "arrays_binary_search", q.length, jbin[0]));

        @SuppressWarnings("unchecked") final HashMap<String, Integer>[] mh = new HashMap[1];
        long[] build = measure(() -> { HashMap<String, Integer> m = new HashMap<>(); for (int i = 0; i < ids.length; i++) m.put(ids[i], i); mh[0] = m; return m.size(); });
        rows.add(row(n, "hashmap_dung_bang", 1, build[0]));
        final HashMap<String, Integer> map = mh[0];
        long[] hm = measure(() -> { long f = 0; for (String id : q) if (map.get(id) != null) f++; return f; });
        rows.add(row(n, "hashmap", q.length, hm[0]));
                @SuppressWarnings("unchecked") final HashTableSV<Integer>[] th = new HashTableSV[1];
        long[] build2 = measure(() -> { HashTableSV<Integer> t = new HashTableSV<>(); for (int i = 0; i < ids.length; i++) t.put(ids[i], i); th[0] = t; return t.size(); });
        rows.add(row(n, "hashtablesv_dung_bang", 1, build2[0]));
        final HashTableSV<Integer> table = th[0];
        long[] ht = measure(() -> { long f = 0; for (String id : q) if (table.get(id) != null) f++; return f; });
        rows.add(row(n, "hashtablesv_tu_cai_dat", q.length, ht[0]));
        if (ht[1] != hm[1]) System.out.println("[LỆCH] HashTableSV tìm thấy " + ht[1] + ", HashMap " + hm[1]);

        System.out.printf("n=%-7d tìm thấy: nhị phân=%d, Arrays.binarySearch=%d, HashMap=%d%s%n",
            n, bin[1], jbin[1], hm[1], (bin[1] == jbin[1] && jbin[1] == hm[1]) ? "" : "  [LỆCH - kiểm tra lại code]");
        return rows;
    }

    public static void main(String[] args) throws Exception {
        System.setOut(new java.io.PrintStream(System.out, true, "UTF-8"));
        ArrayList<String> all = new ArrayList<>();
        System.out.println("=== Đo tìm kiếm mã SV (khởi động 5 lần, đo " + RUNS + " lần, lấy trung vị) ===");
        for (int n : SIZES) all.addAll(bench(n));

        System.out.println("\nn | phương pháp | số lượt | tổng ms | ns mỗi lượt");
        for (String r : all) System.out.println(r.replace(",", " | "));

        File f = new File("bench/search_results.csv");
        f.getParentFile().mkdirs();
        try (PrintWriter w = new PrintWriter(f, StandardCharsets.UTF_8.name())) {
            w.println("n,phuong_phap,so_luot,tong_ms,ns_moi_luot");
            for (String r : all) w.println(r);
        }
        System.out.println("\nĐã ghi bench/search_results.csv (sink=" + sink + ")");
    }
}
