import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HeapTest {
    private static Heap heapOf(int... values) {
        Heap heap = new Heap(values.length);
        for (int value : values) {
            heap.insert(value);
        }
        return heap;
    }

    /** Removes the maximum until the heap is empty; a valid heap yields descending order. */
    private static List<Integer> drain(Heap heap) {
        List<Integer> values = new ArrayList<>();
        while (!heap.isEmpty()) {
            values.add(heap.delete(0));
        }
        return values;
    }

    @Test
    void deletingTheRootYieldsValuesInDescendingOrder() {
        assertEquals(List.of(80, 75, 68, 60, 55, 40), drain(heapOf(60, 80, 40, 75, 55, 68)));
    }

    @Test
    void deletingAtAnyIndexKeepsTheHeapValid() {
        Random random = new Random(42);
        for (int round = 0; round < 500; round++) {
            int size = 1 + random.nextInt(20);
            Heap heap = new Heap(size);
            List<Integer> expected = new ArrayList<>();
            for (int i = 0; i < size; i++) {
                int value = random.nextInt(30);
                heap.insert(value);
                expected.add(value);
            }
            Integer removed = heap.delete(random.nextInt(size));
            assertTrue(expected.remove(removed));
            expected.sort(Collections.reverseOrder());
            assertEquals(expected, drain(heap));
        }
    }

    @Test
    void indexOutsideTheHeapIsRejectedAndChangesNothing() {
        Heap heap = new Heap(10);
        heap.insert(3);
        heap.insert(2);
        heap.insert(1);

        assertThrows(IndexOutOfBoundsException.class, () -> heap.delete(3));
        assertThrows(IndexOutOfBoundsException.class, () -> heap.delete(-1));
        assertEquals(List.of(3, 2, 1), drain(heap));
    }

    @Test
    void emptyAndFullHeapsAreRejected() {
        assertThrows(IndexOutOfBoundsException.class, () -> new Heap(1).delete(0));
        assertThrows(IndexOutOfBoundsException.class, () -> heapOf(1).insert(2));
    }
}
