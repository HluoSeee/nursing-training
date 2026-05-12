package com.nursing.modules.sys.vo;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class LoginVO {
    private String token;
    private UserInfoVO userInfo;
}
