package com.namesorter.service;

import java.util.Comparator;
import java.util.List;

/** Compares two lists of word keys, the way the name orders compare given names. */
final class WordLists {

    private WordLists() {
    }

    /**
     * Compares the words in turn. If all the words they share are equal, the shorter list comes
     * first: "Adam" before "Adam James".
     */
    static <T> int compare(List<T> first, List<T> second, Comparator<? super T> words) {

        int wordsInBoth = Math.min(first.size(), second.size());

        for (int i = 0; i < wordsInBoth; i++) {

            int result = words.compare(first.get(i), second.get(i));

            if (result != 0) {
                return result;
            }
        }

        return Integer.compare(first.size(), second.size());
    }
}
