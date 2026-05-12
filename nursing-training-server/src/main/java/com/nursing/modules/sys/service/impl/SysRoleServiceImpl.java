package com.nursing.modules.sys.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nursing.common.enums.ResultCode;
import com.nursing.common.exception.BusinessException;
import com.nursing.common.vo.PageResult;
import com.nursing.modules.sys.dto.RoleFormDTO;
import com.nursing.modules.sys.entity.SysRole;
import com.nursing.modules.sys.entity.SysRoleMenu;
import com.nursing.modules.sys.mapper.SysRoleMapper;
import com.nursing.modules.sys.mapper.SysRoleMenuMapper;
import com.nursing.modules.sys.service.SysRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

    private final SysRoleMenuMapper roleMenuMapper;

    @Override
    public PageResult<SysRole> pageQuery(long current, long size, String keyword) {
        LambdaQueryWrapper<SysRole> wrapper = Wrappers.<SysRole>lambdaQuery()
                .and(StrUtil.isNotBlank(keyword), w -> w
                        .like(SysRole::getRoleName, keyword)
                        .or().like(SysRole::getRoleCode, keyword))
                .orderByAsc(SysRole::getSortOrder);
        Page<SysRole> page = page(new Page<>(current, size), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), page.getSize(), page.getCurrent());
    }

    @Override
    public List<SysRole> listAll() {
        return list(Wrappers.<SysRole>lambdaQuery().eq(SysRole::getStatus, 1).orderByAsc(SysRole::getSortOrder));
    }

    @Override
    @Transactional
    public void create(RoleFormDTO dto) {
        if (exists(Wrappers.<SysRole>lambdaQuery().eq(SysRole::getRoleCode, dto.getRoleCode()))) {
            throw new BusinessException(ResultCode.ROLE_CODE_EXISTS.getCode(),
                    ResultCode.ROLE_CODE_EXISTS.getMessage());
        }
        SysRole role = new SysRole();
        role.setRoleName(dto.getRoleName());
        role.setRoleCode(dto.getRoleCode());
        role.setDescription(dto.getDescription());
        role.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0);
        role.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        save(role);
        if (dto.getMenuIds() != null) assignMenus(role.getId(), dto.getMenuIds());
    }

    @Override
    @Transactional
    public void update(Long id, RoleFormDTO dto) {
        SysRole role = getById(id);
        if (role == null) throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "角色不存在");
        role.setRoleName(dto.getRoleName());
        role.setRoleCode(dto.getRoleCode());
        role.setDescription(dto.getDescription());
        role.setSortOrder(dto.getSortOrder());
        role.setStatus(dto.getStatus());
        updateById(role);
        roleMenuMapper.delete(Wrappers.<SysRoleMenu>lambdaQuery().eq(SysRoleMenu::getRoleId, id));
        if (dto.getMenuIds() != null) assignMenus(id, dto.getMenuIds());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        removeById(id);
        roleMenuMapper.delete(Wrappers.<SysRoleMenu>lambdaQuery().eq(SysRoleMenu::getRoleId, id));
    }

    @Override
    public List<Long> getMenuIds(Long roleId) {
        return roleMenuMapper.selectList(
                        Wrappers.<SysRoleMenu>lambdaQuery().eq(SysRoleMenu::getRoleId, roleId))
                .stream().map(SysRoleMenu::getMenuId).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void assignMenus(Long roleId, List<Long> menuIds) {
        roleMenuMapper.delete(Wrappers.<SysRoleMenu>lambdaQuery().eq(SysRoleMenu::getRoleId, roleId));
        for (Long menuId : menuIds) {
            SysRoleMenu rm = new SysRoleMenu();
            rm.setRoleId(roleId);
            rm.setMenuId(menuId);
            roleMenuMapper.insert(rm);
        }
    }
}
