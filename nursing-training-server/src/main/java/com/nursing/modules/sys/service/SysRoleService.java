package com.nursing.modules.sys.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nursing.common.vo.PageResult;
import com.nursing.modules.sys.dto.RoleFormDTO;
import com.nursing.modules.sys.entity.SysRole;

import java.util.List;

public interface SysRoleService extends IService<SysRole> {
    PageResult<SysRole> pageQuery(long current, long size, String keyword);
    List<SysRole> listAll();
    void create(RoleFormDTO dto);
    void update(Long id, RoleFormDTO dto);
    void delete(Long id);
    List<Long> getMenuIds(Long roleId);
    void assignMenus(Long roleId, List<Long> menuIds);
}
