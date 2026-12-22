/** Demo for the max-heap: inserts eight values, prints the array, deletes index 1 and prints again. */
public class Main {
    public static void main(String[] args) {
        Heap heap = new Heap(10);
        heap.insert(80);
        heap.insert(75);
        heap.insert(60);
        heap.insert(68);
        heap.insert(55);
        heap.insert(40);
        heap.insert(52);
        heap.insert(67);

        heap.printHeap();
        heap.delete(1);
        heap.printHeap();
    }
}
