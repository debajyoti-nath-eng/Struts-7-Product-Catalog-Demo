package com.example.catalog.service;

import java.util.List;
import java.util.stream.IntStream;

/**
 * One page of results. A class with bean getters (not a record) so JSP/OGNL expressions such as
 * {@code page.totalPages} and the JSON plugin can read it.
 *
 * @param <T> element type
 */
public class Page<T> {

    private final List<T> content;
    private final int number;
    private final int size;
    private final long totalElements;

    /**
     * @param content       the elements on this page
     * @param number        1-based page number
     * @param size          requested page size
     * @param totalElements number of matching elements over all pages
     */
    public Page(List<T> content, int number, int size, long totalElements) {
        this.content = List.copyOf(content);
        this.number = number;
        this.size = size;
        this.totalElements = totalElements;
    }

    public List<T> getContent() {
        return content;
    }

    public int getNumber() {
        return number;
    }

    public int getSize() {
        return size;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public int getTotalPages() {
        return size == 0 ? 0 : (int) ((totalElements + size - 1) / size);
    }

    public boolean isHasPrevious() {
        return number > 1;
    }

    public boolean isHasNext() {
        return number < getTotalPages();
    }

    /** @return index (1-based) of the first element on this page, 0 when empty */
    public long getFirstElement() {
        return content.isEmpty() ? 0 : (long) (number - 1) * size + 1;
    }

    /** @return index (1-based) of the last element on this page, 0 when empty */
    public long getLastElement() {
        return content.isEmpty() ? 0 : getFirstElement() + content.size() - 1;
    }

    /** @return up to seven page numbers around the current page, for the pagination bar */
    public List<Integer> getPageNumbers() {
        int total = getTotalPages();
        int from = Math.max(1, Math.min(number - 3, total - 6));
        int to = Math.min(total, from + 6);
        return IntStream.rangeClosed(from, to).boxed().toList();
    }
}
