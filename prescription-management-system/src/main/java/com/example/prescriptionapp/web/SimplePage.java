package com.example.prescriptionapp.web;

import java.util.List;

public class SimplePage<T> {
    private final List<T> content;
    private final int number;
    private final int size;
    private final long totalElements;

    public SimplePage(List<T> content, int number, int size, long totalElements) {
        this.content = content;
        this.number = number;
        this.size = size;
        this.totalElements = totalElements;
    }

    public List<T> getContent() { return content; }
    public int getNumber() { return number; }
    public int getSize() { return size; }
    public long getTotalElements() { return totalElements; }
    public int getTotalPages() { return size > 0 ? (int) Math.ceil((double) totalElements / size) : 1; }
    public boolean hasNext() { return number + 1 < getTotalPages(); }
    public boolean hasPrevious() { return number > 0; }
    public boolean isEmpty() { return content.isEmpty(); }
}
