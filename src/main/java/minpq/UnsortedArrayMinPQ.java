package minpq;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Unsorted array (or {@link ArrayList}) implementation of the {@link MinPQ} interface.
 *
 * @param <E> the type of elements in this priority queue.
 * @see MinPQ
 */
public class UnsortedArrayMinPQ<E> implements MinPQ<E> {
    /**
     * {@link List} of {@link PriorityNode} objects representing the element-priority pairs in no specific order.
     */
    private final List<PriorityNode<E>> elements;

    /**
     * Constructs an empty instance.
     */
    public UnsortedArrayMinPQ() {
        elements = new ArrayList<>();
    }

    /**
     * Constructs an instance containing all the given elements and their priority values.
     *
     * @param elementsAndPriorities each element and its corresponding priority.
     */
    public UnsortedArrayMinPQ(Map<E, Double> elementsAndPriorities) {
        elements = new ArrayList<>(elementsAndPriorities.size());
        for (Map.Entry<E, Double> entry : elementsAndPriorities.entrySet()) {
            add(entry.getKey(), entry.getValue());
        }
    }

    @Override
    public void add(E element, double priority) {
        if (contains(element)) {
            throw new IllegalArgumentException("Already contains " + element);
        }
        elements.add(new PriorityNode<E>(element, priority));
    }

    @Override
    public boolean contains(E element) {
        for(int i = 0; i < size(); i++){
            if(elements.get(i).getElement().equals(element)){
                return true;
            }
        }
        return false;
    }

    @Override
    public double getPriority(E element) {
        for(int i = 0; i < size(); i++){
            if(elements.get(i).getElement().equals(element)){
                return elements.get(i).getPriority();
            }
        }
        return 0;
    }

    @Override
    public E peekMin() {
        if (isEmpty()) {
            throw new NoSuchElementException("PQ is empty");
        }
        double Min = Integer.MAX_VALUE;
        E MinE = elements.get(0).getElement();
        for(int i = 0; i < size(); i++){
            if(Min > elements.get(i).getPriority()){
                Min = elements.get(i).getPriority();
                MinE = elements.get(i).getElement();
            }
        }
        return MinE;
    }

    @Override
    public E removeMin() {
        if (isEmpty()) {
            throw new NoSuchElementException("PQ is empty");
        }
        E MinE = peekMin();
        for(int i = 0; i < size(); i++){
            if(MinE.equals(elements.get(i).getElement())){
                elements.remove(i);
                return MinE;
            }
        }
        return MinE;
    }

    @Override
    public void changePriority(E element, double priority) {
        if (!contains(element)) {
            throw new NoSuchElementException("PQ does not contain " + element);
        }
        for(int i = 0; i < size(); i++){
            if(element.equals(elements.get(i).getElement())){
                elements.get(i).setPriority(priority);
                return;
            }
        }
    }

    @Override
    public int size() {
        return elements.size();
    }

    @Override
    public String toString() {
        return elements.toString();
    }
}
