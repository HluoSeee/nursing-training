package com.nursing.common.dto;

import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class PageDTO {
    @Min(1)
    private long current = 1;
    @Min(1)
    private long size = 10;
    private String keyword;
    private String sortField;
    private String sortOrder;
}
