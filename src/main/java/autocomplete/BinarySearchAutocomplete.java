package autocomplete;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Binary search implementation of the {@link Autocomplete} interface.
 *
 * @see Autocomplete
 */
public class BinarySearchAutocomplete implements Autocomplete {
    /**
     * {@link List} of added autocompletion terms.
     */
    private final List<CharSequence> elements;

    /**
     * Constructs an empty instance.
     */
    public BinarySearchAutocomplete() {
        elements = new ArrayList<>();
    }

    /**
     * Constructs an instance containing the given terms.
     */
    public BinarySearchAutocomplete(Collection<? extends CharSequence> terms) {
        this();
        addAll(terms);
    }

    @Override
    public void addAll(Collection<? extends CharSequence> terms) {
        for(CharSequence term: terms){
            elements.add(term);
        }
        elements.sort(CharSequence::compare);
    }

    @Override
    public List<CharSequence> allMatches(CharSequence prefix) {
        List<CharSequence> result = new ArrayList<>();
        if (prefix == null || prefix.length() == 0) {
            return result;
        }
        int start = Collections.binarySearch(elements, prefix, CharSequence::compare);
        if(start < 0){
            start = -1 * start - 1;
        }
        for(int i = start; i < elements.size(); i++){
            if(Autocomplete.isPrefixOf(prefix, elements.get(i))){
                result.add(elements.get(i));
            }
            else{
                return result;
            }
        }
        return result;
    }

}
