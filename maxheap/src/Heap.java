/**
 * Fixed-capacity, array-backed binary max-heap of {@code int}s.
 *
 * <p>Supporting data structure rather than a system design. Nodes are stored level by level:
 * the parent of index {@code i} is {@code (i - 1) / 2}, its children are {@code 2i + 1} and
 * {@code 2i + 2}. The invariant is that every parent is greater than or equal to its children,
 * so the maximum is always at index 0.
 *
 * <p>Not thread-safe.
 */
public class Heap {
    private int[] heap;
    private int size;

    public Heap(int capacity){
        heap = new int[capacity];
    }

    /**
     * Adds {@code value} at the next free slot and sifts it up into place. O(log n).
     *
     * @param value the value to insert
     * @throws IndexOutOfBoundsException if the heap is at capacity
     */
    public void insert(int value){
        if(isFull()){
            throw new IndexOutOfBoundsException("Heap is Full");
        }
        heap[size] = value;
        fixHeapAbove(size);
        size++;
    }

    /**
     * Removes the element at an arbitrary array index and restores the heap property. O(log n).
     *
     * <p>The last element is moved into the hole. If it is smaller than its new parent (or the
     * hole is the root) it can only violate the invariant downwards, so it is sifted down;
     * otherwise it may be larger than its new parent and is sifted up.
     *
     * <p>NOTE: {@code index} is not validated against the current size, so deleting an index
     * at or beyond {@code size} silently corrupts the heap rather than throwing.
     *
     * @param index array index of the element to remove (0 removes the maximum)
     * @return the removed value
     * @throws IndexOutOfBoundsException if the heap is empty
     */
    public int delete(int index){
        if(isEmpty()){
            throw new IndexOutOfBoundsException("Heap is Empty");
        }
        int parent = getParent(index);
        int deletedValue = heap[index];

        heap[index] = heap[size-1];
        // NOTE: size-1 still counts the vacated last slot as part of the heap; this is harmless
        // because that slot holds a copy of the value being sifted and swaps need a strictly
        // larger child.
        if(index == 0 || heap[index] < heap[parent]){
            fixHeapBelow(index, size-1);
        }else{
            fixHeapAbove(index);
        }
        size--;
        return deletedValue;
    }

    /**
     * Sift down: repeatedly swaps the node with its larger child until neither child is
     * larger or the node reaches a leaf.
     */
    private void fixHeapBelow(int index, int lastHeapIndex){
        int childToSwap;
        while(index <= lastHeapIndex){
            int leftChild = getChild(index, true);
            int rightChild = getChild(index, false);
            if(leftChild <= lastHeapIndex){
                if(rightChild > lastHeapIndex){
                    childToSwap = leftChild;
                }else{
                    childToSwap = (heap[leftChild] > heap[rightChild] ? leftChild : rightChild);
                }
                if(heap[index] < heap[childToSwap]){
                    int temp = heap[index];
                    heap[index] = heap[childToSwap];
                    heap[childToSwap] = temp;
                }else{
                    break;
                }
                index = childToSwap;
            }else{
                break;
            }
        }
    }

    /**
     * Sift up: shifts smaller ancestors down one level until the right slot for the value at
     * {@code index} is found, then writes it once (avoids a swap per level).
     */
    private void fixHeapAbove(int index){
        int newValue = heap[index];
        while(index>0 && newValue > heap[getParent(index)]){
            heap[index] = heap[getParent(index)];
            index = getParent(index);
        }
        heap[index] = newValue;
    }

    public void printHeap(){
        for(int i=0;i<size;i++){
            System.out.print(heap[i]);
            System.out.print(", ");
        }
        System.out.println();
    }
    public boolean isFull(){
        return size == heap.length;
    }

    public int getParent(int index){
        return (index - 1)/2;
    }

    public boolean isEmpty(){
        return size == 0;
    }

    public int getChild(int index, boolean left){
        return 2*index + (left ? 1 : 2);
    }


}
