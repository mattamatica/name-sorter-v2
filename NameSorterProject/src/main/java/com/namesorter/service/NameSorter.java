package com.namesorter.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import com.namesorter.model.PersonName;

/**
 * Sorts names into an order: {@link NameOrder} unless another order is given. The input list is
 * not changed.
 */
public class NameSorter {

    private final Comparator<PersonName> order;

    public NameSorter() {
        this(new NameOrder());
    }

    public NameSorter(Comparator<PersonName> order) {
        this.order = order;
    }

    public List<PersonName> sort(List<PersonName> names) {

        List<PersonName> sorted = new ArrayList<>(names);

        sorted.sort(order);

        return sorted;
    }
}
