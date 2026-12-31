package com.neerfin.backend.delivery.serviceability.dto;

import org.springframework.data.domain.Page;
import java.util.List;

public class PincodePageResponse {
    private List<PincodeResponse> pincodes;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean last;

    private PincodePageResponse(Page<PincodeResponse> result) {
        pincodes = result.getContent();
        page = result.getNumber();
        size = result.getSize();
        totalElements = result.getTotalElements();
        totalPages = result.getTotalPages();
        last = result.isLast();
    }

    public static PincodePageResponse from(Page<PincodeResponse> result) {
        return new PincodePageResponse(result);
    }
    public List<PincodeResponse> getPincodes() { return pincodes; }
    public int getPage() { return page; }
    public int getSize() { return size; }
    public long getTotalElements() { return totalElements; }
    public int getTotalPages() { return totalPages; }
    public boolean isLast() { return last; }
}
