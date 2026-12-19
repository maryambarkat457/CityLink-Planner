import java.util.Arrays;

/**
 * Our own Min-Heap (priority queue). Each item has a number "key" (distance / cost)
 * and an "id" (the vertex). The smallest key is always at the top.
 * Used by Prim (Module 4) and Dijkstra (Module 5).
 */
public class MinHeap {
    private double[] keys;
    private int[] ids;
    private int size = 0;
    public double lastKey;   // key of the item returned by the last extractMin()

    public MinHeap(int capacity) {
        keys = new double[Math.max(capacity, 4)];
        ids = new int[Math.max(capacity, 4)];
    }

    public boolean isEmpty() { return size == 0; }

    public void insert(double key, int id) {
        if (size == keys.length) {
            keys = Arrays.copyOf(keys, size * 2);
            ids = Arrays.copyOf(ids, size * 2);
        }
        keys[size] = key;
        ids[size] = id;
        siftUp(size);
        size++;
    }

    /** Removes and returns the id with the smallest key. */
    public int extractMin() {
        int topId = ids[0];
        lastKey = keys[0];
        size--;
        keys[0] = keys[size];
        ids[0] = ids[size];
        if (size > 0) siftDown(0);
        return topId;
    }

    private void siftUp(int i) {
        while (i > 0) {
            int p = (i - 1) / 2;
            if (keys[p] <= keys[i]) break;
            swap(i, p);
            i = p;
        }
    }

    private void siftDown(int i) {
        while (true) {
            int l = 2 * i + 1, r = l + 1, smallest = i;
            if (l < size && keys[l] < keys[smallest]) smallest = l;
            if (r < size && keys[r] < keys[smallest]) smallest = r;
            if (smallest == i) break;
            swap(i, smallest);
            i = smallest;
        }
    }

    private void swap(int a, int b) {
        double tk = keys[a]; keys[a] = keys[b]; keys[b] = tk;
        int ti = ids[a]; ids[a] = ids[b]; ids[b] = ti;
    }
}
