package com.nursing.modules.sys.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nursing.common.enums.ResultCode;
import com.nursing.common.exception.BusinessException;
import com.nursing.modules.sys.dto.MenuFormDTO;
import com.nursing.modules.sys.entity.SysMenu;
import com.nursing.modules.sys.entity.SysRoleMenu;
import com.nursing.modules.sys.mapper.SysMenuMapper;
import com.nursing.modules.sys.mapper.SysRoleMenuMapper;
import com.nursing.modules.sys.service.SysMenuService;
import com.nursing.modules.sys.vo.RouterMetaVO;
import com.nursing.modules.sys.vo.RouterVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements SysMenuService {

    private final SysRoleMenuMapper roleMenuMapper;

    @Override
    public List<SysMenu> getMenuTree() {
        List<SysMenu> all = list(Wrappers.<SysMenu>lambdaQuery()
                .orderByAsc(SysMenu::getSortOrder));
        return buildTree(all, 0L);
    }

    @Override
    public List<RouterVO> getRouters(Long userId) {
        List<SysMenu> menus = baseMapper.selectByUserId(userId);
        List<SysMenu> tree = buildTree(menus.stream()
                .filter(m -> m.getMenuType() != 3)
                .collect(Collectors.toList()), 0L);
        return buildRouters(tree);
    }

    @Override
    @Transactional
    public void create(MenuFormDTO dto) {
        SysMenu menu = new SysMenu();
        copyProps(dto, menu);
        save(menu);
    }

    @Override
    @Transactional
    public void update(Long id, MenuFormDTO dto) {
        SysMenu menu = getById(id);
        copyProps(dto, menu);
        updateById(menu);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (count(Wrappers.<SysMenu>lambdaQuery().eq(SysMenu::getParentId, id)) > 0) {
            throw new BusinessException(ResultCode.CATEGORY_HAS_CHILDREN.getCode(), "存在子菜单，无法删除");
        }
        removeById(id);
        roleMenuMapper.delete(Wrappers.<SysRoleMenu>query().eq("menu_id", id));
    }

    private void copyProps(MenuFormDTO dto, SysMenu menu) {
        menu.setParentId(dto.getParentId() != null ? dto.getParentId() : 0L);
        menu.setMenuName(dto.getMenuName());
        menu.setMenuType(dto.getMenuType());
        menu.setPath(dto.getPath());
        menu.setComponent(dto.getComponent());
        menu.setIcon(dto.getIcon());
        menu.setPermission(dto.getPermission());
        menu.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0);
        menu.setVisible(dto.getVisible() != null ? dto.getVisible() : 1);
        menu.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
    }

    private List<SysMenu> buildTree(List<SysMenu> list, Long parentId) {
        return list.stream()
                .filter(m -> m.getParentId().equals(parentId))
                .peek(m -> m.setChildren(buildTree(list, m.getId())))
                .collect(Collectors.toList());
    }

    private List<RouterVO> buildRouters(List<SysMenu> tree) {
        return tree.stream().map(m -> RouterVO.builder()
                .id(m.getId())
                .parentId(m.getParentId())
                .name(m.getMenuName())
                .path(m.getPath())
                .component(m.getComponent())
                .meta(RouterMetaVO.builder()
                        .title(m.getMenuName())
                        .icon(m.getIcon())
                        .hidden(m.getVisible() == 0)
                        .alwaysShow(m.getMenuType() == 1)
                        .build())
                .children(m.getChildren() != null ? buildRouters(m.getChildren()) : null)
                .build()).collect(Collectors.toList());
    }
}
