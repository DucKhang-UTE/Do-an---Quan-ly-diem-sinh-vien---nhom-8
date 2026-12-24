package QuanLyDiemSinhVien;

public class HashTableSV<V> {
    private static class Node<V> {
        final String key;
        V value;
        Node<V> next;
        Node(String key, V value, Node<V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private Node<V>[] buckets;
    private int size = 0;
    private static final double MAX_LOAD = 0.75;

    @SuppressWarnings("unchecked")
    public HashTableSV() { buckets = (Node<V>[]) new Node[16]; }

    public int size() { return size; }

    @SuppressWarnings("unchecked")
public void clear() { buckets = (Node<V>[]) new Node[16]; size = 0; }

    public int capacity() { return buckets.length; }

    public double loadFactor() { return (double) size / buckets.length; }

    public int maxChainLength() {
        int max = 0;
        for (Node<V> head : buckets) {
            int len = 0;
            for (Node<V> n = head; n != null; n = n.next) len++;
            max = Math.max(max, len);
        }
        return max;
    }

    private static int hash(String key, int capacity) {
        int h = 0;
        for (int i = 0; i < key.length(); i++) {
            h = h * 31 + key.charAt(i);
        }
        return (h & 0x7fffffff) % capacity;
    }

    public void put(String key, V value) {
        if (key == null) throw new IllegalArgumentException("key không được null");
        int idx = hash(key, buckets.length);
        for (Node<V> n = buckets[idx]; n != null; n = n.next) {
            if (n.key.equals(key)) {
                n.value = value;
                return;
            }
        }
        buckets[idx] = new Node<>(key, value, buckets[idx]);
        size++;
        if ((double) size / buckets.length > MAX_LOAD) rehash();
    }

    public V get(String key) {
        if (key == null) return null;
        for (Node<V> n = buckets[hash(key, buckets.length)]; n != null; n = n.next) {
            if (n.key.equals(key)) return n.value;
        }
        return null;
    }

    public V remove(String key) {
        if (key == null) return null;
        int idx = hash(key, buckets.length);
        Node<V> prev = null;
        for (Node<V> n = buckets[idx]; n != null; prev = n, n = n.next) {
            if (n.key.equals(key)) {
                if (prev == null) buckets[idx] = n.next;
                else prev.next = n.next;
                size--;
                return n.value;
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private void rehash() {
        Node<V>[] old = buckets;
        buckets = (Node<V>[]) new Node[old.length * 2];
        for (Node<V> head : old) {
            while (head != null) {
                Node<V> next = head.next;
                int idx = hash(head.key, buckets.length);
                head.next = buckets[idx];
                buckets[idx] = head;
                head = next;
            }
        }
    }
}