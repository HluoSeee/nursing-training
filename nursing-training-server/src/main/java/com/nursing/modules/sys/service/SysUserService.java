package com.nursing.modules.sys.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nursing.common.vo.PageResult;
import com.nursing.modules.sys.dto.UserFormDTO;
import com.nursing.modules.sys.dto.UserPageDTO;
import com.nursing.modules.sys.entity.SysUser;

import java.util.Map;

public interface SysUserService extends IService<SysUser> {
    PageResult<SysUser> pageQuery(UserPageDTO dto);
    void create(UserFormDTO dto);
    void update(Long id, UserFormDTO dto);
    void delete(Long id);
    void updateStatus(Long id, Integer status);
    String resetPassword(Long id);
    Map<String, Object> getUserDetail(Long id);
}
