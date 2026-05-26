package autocomplete;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class TrieAutocomplete implements Autocomplete{
    private static final int R = 256;        // extended ASCII


    private Node overallroot;      // root of trie
    private int n;          // number of keys in trie

    public TrieAutocomplete(){
      overallroot = null;
      n = 0;
    }

    public int size(){
      return n;
    }

    private static class Node {
        private boolean isTerm;
        private Node[] next = new Node[R];
    }

    private Node get(Node x, CharSequence key, int d) {
        if (x == null) return null;
        if (d == key.length()) return x;
        char c = key.charAt(d);
        return get(x.next[c], key, d+1);
    }

    public void put(CharSequence key) {
        if (key == null) throw new IllegalArgumentException("first argument to put() is null");
        else overallroot = put(overallroot, key, 0);
    }

    private Node put(Node x, CharSequence key, int d) {
        if (x == null) x = new Node();
        if (d == key.length()) {
            if (!x.isTerm) n++;
            x.isTerm = true;
            return x;
        }
        char c = key.charAt(d);
        x.next[c] = put(x.next[c], key, d+1);
        return x;
    }

    @Override
    public void addAll(Collection<? extends CharSequence> terms) {
      if (terms == null) {
        throw new IllegalArgumentException("terms is null");
      }
      for(CharSequence term : terms){
        this.put(term);
      }
    }

    public List<CharSequence> keysWithPrefix(CharSequence prefix) {
        List<CharSequence> results = new ArrayList<CharSequence>();
        Node x = get(overallroot, prefix, 0);
        collect(x, new StringBuilder(prefix), results);
        return results;
    }

    private void collect(Node x, StringBuilder prefix, List<CharSequence> results) {
        if (x == null) return;
        if (x.isTerm) results.add(prefix.toString());
        for (char c = 0; c < R; c++) {
            prefix.append(c);
            collect(x.next[c], prefix, results);
            prefix.deleteCharAt(prefix.length() - 1);
        }
    }

    @Override
    public List<CharSequence> allMatches(CharSequence prefix) {
      if (prefix == null) {
        throw new IllegalArgumentException("prefix is null");
      }
      return keysWithPrefix(prefix);
    }
}