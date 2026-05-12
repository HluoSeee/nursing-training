package com.nursing.modules.sys.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.nursing.common.vo.ApiResult;
import com.nursing.common.vo.PageResult;
import com.nursing.modules.sys.dto.RoleFormDTO;
import com.nursing.modules.sys.entity.SysRole;
import com.nursing.modules.sys.service.SysRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "角色管理")
@RestController
@RequestMapping("/api/v1/sys/role")
@RequiredArgsConstructor
public class SysRoleController {

    private final SysRoleService roleService;

    @SaCheckPermission("sys:role:list")
    @Operation(summary = "分页查询")
    @GetMapping("/page")
    public ApiResult<PageResult<SysRole>> page(@RequestParam(defaultValue = "1") long current,
                                                @RequestParam(defaultValue = "10") long size,
                                                @RequestParam(required = false) String keyword) {
        return ApiResult.ok(roleService.pageQuery(current, size, keyword));
    }

    @SaCheckPermission("sys:role:list")
    @Operation(summary = "所有角色")
    @GetMapping("/all")
    public ApiResult<List<SysRole>> all() {
        return ApiResult.ok(roleService.listAll());
    }

    @SaCheckPermission("sys:role:add")
    @Operation(summary = "新增角色")
    @PostMapping
    public ApiResult<Void> create(@Valid @RequestBody RoleFormDTO dto) {
        roleService.create(dto);
        return ApiResult.ok();
    }

    @SaCheckPermission("sys:role:edit")
    @Operation(summary = "修改角色")
    @PutMapping("/{id}")
    public ApiResult<Void> update(@PathVariable Long id, @Valid @RequestBody RoleFormDTO dto) {
        roleService.update(id, dto);
        return ApiResult.ok();
    }

    @SaCheckPermission("sys:role:delete")
    @Operation(summary = "删除角色")
    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable Long id) {
        roleService.delete(id);
        return ApiResult.ok();
    }

    @SaCheckPermission("sys:role:list")
    @Operation(summary = "获取角色菜单")
    @GetMapping("/{id}/menus")
    public ApiResult<List<Long>> menus(@PathVariable Long id) {
        return ApiResult.ok(roleService.getMenuIds(id));
    }

    @SaCheckPermission("sys:role:assign")
    @Operation(summary = "分配菜单")
    @PutMapping("/{id}/menus")
    public ApiResult<Void> assignMenus(@PathVariable Long id, @RequestBody List<Long> menuIds) {
        roleService.assignMenus(id, menuIds);
        return ApiResult.ok();
    }
}
