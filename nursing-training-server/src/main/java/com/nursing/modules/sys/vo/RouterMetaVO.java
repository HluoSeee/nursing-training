package com.nursing.modules.sys.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RouterMetaVO {
    private String title;
    private String icon;
    private boolean hidden;
    private boolean alwaysShow;
}
