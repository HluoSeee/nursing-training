package com.nursing.modules.sys.vo;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class RouterVO {
    private Long id;
    private Long parentId;
    private String name;
    private String path;
    private String component;
    private String redirect;
    private RouterMetaVO meta;
    private List<RouterVO> children;
}
