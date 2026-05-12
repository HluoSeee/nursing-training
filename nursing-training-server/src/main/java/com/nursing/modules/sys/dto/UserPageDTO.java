package com.nursing.modules.sys.dto;

import com.nursing.common.dto.PageDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class UserPageDTO extends PageDTO {
    private Integer status;
}
