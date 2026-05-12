package com.nursing.modules.sys.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.nursing.common.vo.ApiResult;
import com.nursing.modules.sys.dto.MenuFormDTO;
import com.nursing.modules.sys.entity.SysMenu;
import com.nursing.modules.sys.service.SysMenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "菜单管理")
@RestController
@RequestMapping("/api/v1/sys/menu")
@RequiredArgsConstructor
public class SysMenuController {

    private final SysMenuService menuService;

    @SaCheckPermission("sys:menu:list")
    @Operation(summary = "菜单树")
    @GetMapping("/tree")
    public ApiResult<List<SysMenu>> tree() {
        return ApiResult.ok(menuService.getMenuTree());
    }

    @SaCheckPermission("sys:menu:add")
    @Operation(summary = "新增菜单")
    @PostMapping
    public ApiResult<Void> create(@Valid @RequestBody MenuFormDTO dto) {
        menuService.create(dto);
        return ApiResult.ok();
    }

    @SaCheckPermission("sys:menu:edit")
    @Operation(summary = "修改菜单")
    @PutMapping("/{id}")
    public ApiResult<Void> update(@PathVariable Long id, @Valid @RequestBody MenuFormDTO dto) {
        menuService.update(id, dto);
        return ApiResult.ok();
    }

    @SaCheckPermission("sys:menu:delete")
    @Operation(summary = "删除菜单")
    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable Long id) {
        menuService.delete(id);
        return ApiResult.ok();
    }
}
