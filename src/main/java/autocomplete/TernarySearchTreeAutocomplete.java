package autocomplete;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Queue;

/**
 * Ternary search tree (TST) implementation of the {@link Autocomplete} interface.
 *
 * @see Autocomplete
 */
public class TernarySearchTreeAutocomplete implements Autocomplete {
    /**
     * The overall root of the tree: the first character of the first autocompletion term added to this tree.
     */
    private Node overallRoot;
    private int size;

    /**
     * Constructs an empty instance.
     */
    public TernarySearchTreeAutocomplete() {
        overallRoot = null;
        size = 0;
    }

    /**
     * Constructs an instance containing the given terms.
     */
    public TernarySearchTreeAutocomplete(Collection<? extends CharSequence> terms) {
        this();
        addAll(terms);
    }

    public boolean contains(CharSequence key) {
        if (key == null) {
            throw new IllegalArgumentException("argument to contains() is null");
        }
        return get(key);
    }

    public void put(CharSequence key) {
        if (key == null) {
            throw new IllegalArgumentException("calls put() with null key");
        }
        if (!contains(key)) size++;
        overallRoot = put(overallRoot, key, 0);
    }

    private Node put(Node x, CharSequence key, int d) {
        char data = key.charAt(d);
        if (x == null) {
            x = new Node(data);
        }
        if      (data < x.data)               x.left  = put(x.left,  key, d);
        else if (data > x.data)               x.right = put(x.right, key, d);
        else if (d < key.length() - 1)  x.mid   = put(x.mid,   key, d+1);
        else                            x.isTerm = true;
        return x;
    }

    public boolean get(CharSequence key) {
        if (key == null) {
            throw new IllegalArgumentException("calls get() with null argument");
        }
        if (key.length() == 0) throw new IllegalArgumentException("key must have length >= 1");
        Node x = get(overallRoot, key, 0);
        if (x == null) return false;
        return true;
    }

    private Node get(Node x, CharSequence key, int d) {
        if (x == null) return null;
        if (key.length() == 0) throw new IllegalArgumentException("key must have length >= 1");
        char data = key.charAt(d);
        if      (data < x.data)              return get(x.left,  key, d);
        else if (data > x.data)              return get(x.right, key, d);
        else if (d < key.length() - 1) return get(x.mid,   key, d+1);
        else                           return x;
    }

    public List<CharSequence> keysWithPrefix(CharSequence prefix) {
        if (prefix == null) {
            throw new IllegalArgumentException("calls keysWithPrefix() with null argument");
        }
        List<CharSequence> keys = new ArrayList<>();
        Node x = get(overallRoot, prefix, 0);
        if (x == null) return keys;
        if (x.isTerm) keys.add(prefix);
        collect(x.mid, new StringBuilder(prefix), keys);
        return keys;
    }

    // all keys in subtrie rooted at x with given prefix
    private void collect(Node x, StringBuilder prefix, List<CharSequence> keys) {
        if (x == null) return;
        collect(x.left,  prefix, keys);
        if (x.isTerm) keys.add(prefix.toString() + x.data);
        collect(x.mid,   prefix.append(x.data), keys);
        prefix.deleteCharAt(prefix.length() - 1);
        collect(x.right, prefix, keys);
    }

    @Override
    public void addAll(Collection<? extends CharSequence> terms) {
        for(CharSequence term : terms){
            this.put(term);
        }
    }

    @Override
    public List<CharSequence> allMatches(CharSequence prefix) {
        List<CharSequence> result = new ArrayList<>();
        if (prefix == null || prefix.length() == 0) {
            return result;
        }
        return keysWithPrefix(prefix);
    }

    /**
     * A search tree node representing a single character in an autocompletion term.
     */
    private static class Node {
        private final char data;
        private boolean isTerm;
        private Node left;
        private Node mid;
        private Node right;

        public Node(char data) {
            this.data = data;
            this.isTerm = false;
            this.left = null;
            this.mid = null;
            this.right = null;
        }
    }
}
