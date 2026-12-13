package com.namesorter.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import com.namesorter.model.PersonName;

/**
 * Sorts names into an order: {@link NameOrder} unless another order is given. The input list is
 * not changed.
 *
 * <p>If the order is a {@link KeyedOrder}, each name's key is built once, before the sort. Any
 * other {@link Comparator} is used as it is.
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

        if (order instanceof KeyedOrder<?> keyedOrder) {
            return sortByKey(keyedOrder, names);
        }

        List<PersonName> sorted = new ArrayList<>(names);

        sorted.sort(order);

        return sorted;
    }

    private static <K extends Comparable<? super K>> List<PersonName> sortByKey(
            KeyedOrder<K> keyedOrder, List<PersonName> names) {

        List<KeyedName<K>> keyed = new ArrayList<>(names.size());

        for (PersonName name : names) {
            keyed.add(new KeyedName<>(keyedOrder.keyOf(name), name));
        }

        keyed.sort((first, second) -> first.key().compareTo(second.key()));

        List<PersonName> sorted = new ArrayList<>(keyed.size());

        for (KeyedName<K> entry : keyed) {
            sorted.add(entry.name());
        }

        return sorted;
    }

    private record KeyedName<K>(K key, PersonName name) {
    }
}
