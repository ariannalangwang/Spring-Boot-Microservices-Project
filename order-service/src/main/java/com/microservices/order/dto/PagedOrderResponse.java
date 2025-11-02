package com.microservices.order.dto;

import java.util.List;

public class PagedOrderResponse {
    private List<OrderResponse> items;
    private boolean hasNext;
    private String nextPagingState;
    private int pageSize;

    public PagedOrderResponse() {}

    public PagedOrderResponse(List<OrderResponse> items, boolean hasNext, String nextPagingState, int pageSize) {
        this.items = items;
        this.hasNext = hasNext;
        this.nextPagingState = nextPagingState;
        this.pageSize = pageSize;
    }

    public List<OrderResponse> getItems() { return items; }
    public boolean isHasNext() { return hasNext; }
    public String getNextPagingState() { return nextPagingState; }
    public int getPageSize() { return pageSize; }

    public void setItems(List<OrderResponse> items) { this.items = items; }
    public void setHasNext(boolean hasNext) { this.hasNext = hasNext; }
    public void setNextPagingState(String nextPagingState) { this.nextPagingState = nextPagingState; }
    public void setPageSize(int pageSize) { this.pageSize = pageSize; }
}


