package com.example.TestCode.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PaginationMetadata {

    private int page;

    private int size;

    private long totalElements;

    private int totalPages;

    private boolean first;

    private boolean last;

}
