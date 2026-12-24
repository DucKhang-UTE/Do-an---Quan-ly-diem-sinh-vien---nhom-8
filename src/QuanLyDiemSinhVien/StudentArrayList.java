package QuanLyDiemSinhVien;

public class StudentArrayList {
    private Student[] data;
    private int size;
    private static final int INITIAL_CAPACITY = 16;

    public StudentArrayList() {
        this.data = new Student[INITIAL_CAPACITY];
        this.size = 0;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void add(Student s) {
        if (size == data.length) {
            grow();
        }
        data[size++] = s;
    }

    public Student get(int index) {
        checkIndex(index);
        return data[index];
    }

    public void set(int index, Student s) {
        checkIndex(index);
        data[index] = s;
    }

    public Student remove(int index) {
        checkIndex(index);
        Student removed = data[index];
        for (int i = index; i < size - 1; i++) {
            data[i] = data[i + 1];
        }
        data[--size] = null;
        return removed;
    }

    private void grow() {
        Student[] newData = new Student[data.length * 2];
        System.arraycopy(data, 0, newData, 0, size);
        data = newData;
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
    }
}
