package com.namesorter.service;

import com.namesorter.model.PersonName;

import java.util.Comparator;

/**
 * A sort order that compares names by a key built from each name.
 *
 * <p>Building a key can cost more than comparing two keys. {@link NameSorter} therefore builds
 * one key for each name before it sorts, instead of two keys for each of the n log n
 * comparisons. The order can still be used as a plain {@link Comparator}.
 *
 * @param <K> the key type; equal keys mean equal positions in the order
 */
public interface KeyedOrder<K extends Comparable<? super K>> extends Comparator<PersonName> {

    K keyOf(PersonName name);

    @Override
    default int compare(PersonName first, PersonName second) {
        return keyOf(first).compareTo(keyOf(second));
    }
}
