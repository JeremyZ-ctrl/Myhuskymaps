package minpq;

import java.security.Key;
import java.util.*;

/**
 * Optimized binary heap implementation of the {@link MinPQ} interface.
 *
 * @param <E> the type of elements in this priority queue.
 * @see MinPQ
 */
public class OptimizedHeapMinPQ<E> implements MinPQ<E> {
    /**
     * {@link List} of {@link PriorityNode} objects representing the heap of element-priority pairs.
     */
    private final List<PriorityNode<E>> elements;
    /**
     * {@link Map} of each element to its associated index in the {@code elements} heap.
     */
    private final Map<E, Integer> elementsToIndex;

    /**
     * Constructs an empty instance.
     */
    public OptimizedHeapMinPQ() {
        elements = new ArrayList<>();
        elementsToIndex = new HashMap<>();
        elements.add(null);
    }

    /**
     * Constructs an instance containing all the given elements and their priority values.
     *
     * @param elementsAndPriorities each element and its corresponding priority.
     */
    public OptimizedHeapMinPQ(Map<E, Double> elementsAndPriorities) {
        this();
        for(E element: elementsAndPriorities.keySet()){
            add(element, elementsAndPriorities.get(element));
        }
    }

    @Override
    public void add(E element, double priority) {
        if (contains(element)) {
            throw new IllegalArgumentException("Already contains " + element);
        }
        elements.add(new PriorityNode<E>(element, priority));
        elementsToIndex.put(element, size());
        swim(elements.size() - 1);
    }

    private void swim(int k) {
        while (k > 1 && greater(k/2, k)) {
            exch(k/2, k);
            k = k/2;
        }
    }

    private void sink(int k) {
        while (2*k <= size()) {
            int j = 2*k;
            if (j < size() && greater(j, j+1)) j++;
            if (!greater(k, j)) break;
            exch(k, j);
            k = j;
        }
    }

    private boolean greater(int i, int j) {
        return elements.get(i).getPriority() - elements.get(j).getPriority() > 0;
    }

    private void exch(int i, int j) {
        PriorityNode<E> swap = elements.get(i);
        elements.set(i, elements.get(j));
        elementsToIndex.put(elements.get(i).getElement(), i);
        elements.set(j, swap);
        elementsToIndex.put(elements.get(j).getElement(), j);
    }

    @Override
    public boolean contains(E element) {
        return elementsToIndex.containsKey(element);
    }

    @Override
    public double getPriority(E element) {
        return elements.get(elementsToIndex.get(element)).getPriority();
    }

    @Override
    public E peekMin() {
        if (isEmpty()) {
            throw new NoSuchElementException("PQ is empty");
        }
        return elements.get(1).getElement();
    }

    @Override
    public E removeMin() {
        if (isEmpty()) {
            throw new NoSuchElementException("PQ is empty");
        }
        E Min = peekMin();
        exch(1, size());
        elements.remove(size());
        elementsToIndex.remove(Min);
        sink(1);
        return Min;
    }

    @Override
    public void changePriority(E element, double priority) {
        if (!contains(element)) {
            throw new NoSuchElementException("PQ does not contain " + element);
        }
        int index = elementsToIndex.get(element);
        double oldPriority = elements.get(index).getPriority();

        elements.set(index, new PriorityNode<E>(element, priority));
        if (priority < oldPriority) {
            swim(index);
        } else if (priority > oldPriority) {
            sink(index);
        }

    }

    @Override
    public int size() {
        return elements.size() - 1;
    }

    @Override
    public String toString() {
        return elements + ", " + elementsToIndex;
    }
}
