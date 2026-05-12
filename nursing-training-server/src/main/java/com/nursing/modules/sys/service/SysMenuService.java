package com.nursing.modules.sys.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nursing.modules.sys.dto.MenuFormDTO;
import com.nursing.modules.sys.entity.SysMenu;
import com.nursing.modules.sys.vo.RouterVO;

import java.util.List;

public interface SysMenuService extends IService<SysMenu> {
    List<SysMenu> getMenuTree();
    List<RouterVO> getRouters(Long userId);
    void create(MenuFormDTO dto);
    void update(Long id, MenuFormDTO dto);
    void delete(Long id);
}
