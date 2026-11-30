package datastructures;

public class MinHeap<T> {
    private static class HeapItem<T> {
        T data;
        int priority;
        HeapItem(T data, int priority) {
            this.data = data;
            this.priority = priority;
        }
    }

    private HeapItem<T>[] heap;
    private int size;

    @SuppressWarnings("unchecked")
    public MinHeap(int capacity) {
        heap = new HeapItem[Math.max(capacity, 16)];
        size = 0;
    }

    public void insert(T item, int priority) {
        if (size == heap.length) resize();
        heap[size] = new HeapItem<>(item, priority);
        heapifyUp(size);
        size++;
    }

    public T extractMin() {
        if (isEmpty()) return null;
        T minData = heap[0].data;
        heap[0] = heap[size - 1];
        heap[size - 1] = null;
        size--;
        if (size > 0) heapifyDown(0);
        return minData;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    private void heapifyUp(int idx) {
        while (idx > 0) {
            int parent = (idx - 1) / 2;
            if (heap[idx].priority < heap[parent].priority) {
                swap(idx, parent);
                idx = parent;
            } else break;
        }
    }

    private void heapifyDown(int idx) {
        while (true) {
            int left = 2 * idx + 1;
            int right = 2 * idx + 2;
            int smallest = idx;

            if (left < size && heap[left].priority < heap[smallest].priority) smallest = left;
            if (right < size && heap[right].priority < heap[smallest].priority) smallest = right;

            if (smallest != idx) {
                swap(idx, smallest);
                idx = smallest;
            } else break;
        }
    }

    private void swap(int i, int j) {
        HeapItem<T> temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        HeapItem<T>[] newHeap = new HeapItem[heap.length * 2];
        System.arraycopy(heap, 0, newHeap, 0, size);
        heap = newHeap;
    }
}
