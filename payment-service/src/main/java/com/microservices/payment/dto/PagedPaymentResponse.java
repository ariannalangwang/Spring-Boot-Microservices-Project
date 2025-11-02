package com.microservices.payment.dto;

import java.util.List;

public class PagedPaymentResponse {
    private List<PaymentDto> items;
    private boolean hasNext;
    private boolean hasPrevious;
    private int currentPage;
    private int totalPages;
    private long totalElements;
    private int pageSize;

    public PagedPaymentResponse() {}

    public PagedPaymentResponse(List<PaymentDto> items, boolean hasNext, boolean hasPrevious, 
                               int currentPage, int totalPages, long totalElements, int pageSize) {
        this.items = items;
        this.hasNext = hasNext;
        this.hasPrevious = hasPrevious;
        this.currentPage = currentPage;
        this.totalPages = totalPages;
        this.totalElements = totalElements;
        this.pageSize = pageSize;
    }

    public List<PaymentDto> getItems() {
        return items;
    }

    public void setItems(List<PaymentDto> items) {
        this.items = items;
    }

    public boolean isHasNext() {
        return hasNext;
    }

    public void setHasNext(boolean hasNext) {
        this.hasNext = hasNext;
    }

    public boolean isHasPrevious() {
        return hasPrevious;
    }

    public void setHasPrevious(boolean hasPrevious) {
        this.hasPrevious = hasPrevious;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public void setCurrentPage(int currentPage) {
        this.currentPage = currentPage;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public void setTotalElements(long totalElements) {
        this.totalElements = totalElements;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    @Override
    public String toString() {
        return "PagedPaymentResponse{" +
                "items=" + items +
                ", hasNext=" + hasNext +
                ", hasPrevious=" + hasPrevious +
                ", currentPage=" + currentPage +
                ", totalPages=" + totalPages +
                ", totalElements=" + totalElements +
                ", pageSize=" + pageSize +
                '}';
    }
}
