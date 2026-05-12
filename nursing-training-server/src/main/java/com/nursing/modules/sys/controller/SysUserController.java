package com.nursing.modules.sys.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.nursing.common.vo.ApiResult;
import com.nursing.common.vo.PageResult;
import com.nursing.modules.sys.dto.UserFormDTO;
import com.nursing.modules.sys.dto.UserPageDTO;
import com.nursing.modules.sys.entity.SysUser;
import com.nursing.modules.sys.service.SysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.*;
import java.util.stream.Collectors;

@Tag(name = "用户管理")
@RestController
@RequestMapping("/api/v1/sys/user")
@RequiredArgsConstructor
public class SysUserController {

    private final SysUserService userService;

    @Operation(summary = "用户简单列表")
    @GetMapping("/simple")
    public ApiResult<List<Map<String, Object>>> simple() {
        List<SysUser> users = userService.list(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getStatus, 1).eq(SysUser::getIsDeleted, 0));
        return ApiResult.ok(users.stream().map(u -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", u.getId()); m.put("username", u.getUsername()); m.put("nickname", u.getNickname());
            return m;
        }).collect(Collectors.toList()));
    }

    @SaCheckPermission("sys:user:list")
    @Operation(summary = "分页查询")
    @GetMapping("/page")
    public ApiResult<PageResult<SysUser>> page(UserPageDTO dto) {
        return ApiResult.ok(userService.pageQuery(dto));
    }

    @SaCheckPermission("sys:user:list")
    @Operation(summary = "用户详情")
    @GetMapping("/{id}")
    public ApiResult<Map<String, Object>> detail(@PathVariable Long id) {
        return ApiResult.ok(userService.getUserDetail(id));
    }

    @SaCheckPermission("sys:user:add")
    @Operation(summary = "新增用户")
    @PostMapping
    public ApiResult<Void> create(@Valid @RequestBody UserFormDTO dto) {
        userService.create(dto);
        return ApiResult.ok();
    }

    @SaCheckPermission("sys:user:edit")
    @Operation(summary = "修改用户")
    @PutMapping("/{id}")
    public ApiResult<Void> update(@PathVariable Long id, @Valid @RequestBody UserFormDTO dto) {
        userService.update(id, dto);
        return ApiResult.ok();
    }

    @SaCheckPermission("sys:user:delete")
    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return ApiResult.ok();
    }

    @SaCheckPermission("sys:user:edit")
    @Operation(summary = "修改状态")
    @PutMapping("/{id}/status")
    public ApiResult<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        userService.updateStatus(id, status);
        return ApiResult.ok();
    }

    @SaCheckPermission("sys:user:edit")
    @Operation(summary = "重置密码")
    @PutMapping("/{id}/password")
    public ApiResult<String> resetPassword(@PathVariable Long id) {
        String newPwd = userService.resetPassword(id);
        return ApiResult.ok("密码已重置为: " + newPwd, newPwd);
    }
}
