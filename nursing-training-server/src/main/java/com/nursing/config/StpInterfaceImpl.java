package com.nursing.config;

import cn.dev33.satoken.stp.StpInterface;
import com.nursing.modules.sys.entity.SysMenu;
import com.nursing.modules.sys.entity.SysRole;
import com.nursing.modules.sys.mapper.SysMenuMapper;
import com.nursing.modules.sys.mapper.SysRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class StpInterfaceImpl implements StpInterface {

    private final SysRoleMapper roleMapper;
    private final SysMenuMapper menuMapper;

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        List<SysMenu> menus = menuMapper.selectByUserId(Long.valueOf(loginId.toString()));
        return menus.stream()
                .map(SysMenu::getPermission)
                .filter(p -> p != null && !p.isEmpty())
                .distinct()
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        List<SysRole> roles = roleMapper.selectByUserId(Long.valueOf(loginId.toString()));
        return roles.stream()
                .map(SysRole::getRoleCode)
                .collect(Collectors.toList());
    }
}
