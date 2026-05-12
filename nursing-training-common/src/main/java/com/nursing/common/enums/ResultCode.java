package com.nursing.common.enums;

import lombok.Getter;

@Getter
public enum ResultCode {
    SUCCESS(200, "操作成功"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "无权限"),
    NOT_FOUND(404, "资源不存在"),
    BAD_REQUEST(400, "参数错误"),
    ERROR(500, "服务器内部错误"),
    USERNAME_EXISTS(1001, "用户名已存在"),
    USER_NOT_FOUND(1002, "用户不存在"),
    PASSWORD_ERROR(1003, "密码错误"),
    ROLE_CODE_EXISTS(1010, "角色编码已存在"),
    CATEGORY_HAS_CHILDREN(1020, "该分类下存在子分类"),
    CATEGORY_HAS_CONTENT(1021, "该分类下有内容，无法删除");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
