public class maxHeap<T extends Comparable<T>> {
    private T[] heap;
    private int capacity;
    private int heapSize;

    @SuppressWarnings("unchecked")
    private void initializeHeap(int capacity) {
        this.heap = (T[]) new Comparable[capacity + 1];
        this.heapSize = 0;
        this.capacity = capacity;
    }

    public maxHeap(int capacity) {
        initializeHeap(capacity);
    }

    public maxHeap(T[] array) {
        this(array.length);
        for (int i = 0; i < array.length; i++)
            this.heap[i + 1] = array[i];

        this.heapSize = array.length;
        this.capacity = array.length;

        buildHeapBottomUp();
    }

    public boolean isFull() {
        return this.heapSize == this.capacity;
    }

    public boolean isEmpty() {
        return this.heapSize == 0;
    }

    public void clear() {
        this.heapSize = 0;
    }

    public T peek() {
        if (isEmpty()) return null;
        return this.heap[1];
    }

    public int getCapacity() {
        return this.capacity;
    }

    public int getHeapSize() {
        return this.heapSize;
    }

    private void percolateUp(int idx) {
        while (idx > 1) {
            int pidx = idx / 2;

            if (heap[pidx].compareTo(heap[idx]) < 0) {
                T temp = heap[pidx];
                heap[pidx] = heap[idx];
                heap[idx] = temp;

                idx = pidx;
                } 
            else {
                break;
            }
        }
    }

    private void buildHeapBottomUp() {
        for (int i = heapSize / 2; i >= 1; i--) {
            percolateDown(i);
        }
    }

    private void percolateDown(int idx) {
        boolean flag = false;
        int left = 0;
        int right;
        T temp;
        int larger;
        while (!flag && idx <= heapSize / 2) {
            left = 2 * idx;
            right = 2 * idx + 1;
            larger = left;
            if (right <= heapSize && heap[right] != null && heap[left].compareTo(heap[right]) < 0) {
                larger = right;
            }

            if (heap[larger].compareTo(heap[idx]) > 0) {
                temp = heap[larger];
                heap[larger] = heap[idx];
                heap[idx] = temp;
                idx = larger;
            } else {
                flag = true;
            }
        }
    }

    public void insert(T key) {
        if (isFull()) {
            System.out.println("FULL");
            return;
        }
        heapSize++;
        heap[heapSize] = key;
        percolateUp(heapSize);
    }

    public T dequeue() {
        if (isEmpty()) return null;
        T temp = heap[1];
        heap[1] = heap[heapSize];
        heap[heapSize] = null;
        heapSize--;
        percolateDown(1);
        return temp;
    }

    @Override
    public String toString() {
        if (isEmpty()) return "[]";
        String str = "[";
        for (int i = 1; i <= this.heapSize; i++) {
            str += heap[i];
            if (i < this.heapSize) {
                str += ", ";
            }
        }
        return str + "]";
    }
}
