package com.nursing.modules.sys.service.impl;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nursing.common.enums.ResultCode;
import com.nursing.common.exception.BusinessException;
import com.nursing.common.vo.PageResult;
import com.nursing.modules.sys.dto.UserFormDTO;
import com.nursing.modules.sys.dto.UserPageDTO;
import com.nursing.modules.sys.entity.*;
import com.nursing.modules.sys.mapper.*;
import com.nursing.modules.sys.service.SysUserService;
import lombok.RequiredArgsConstructor;
import cn.hutool.crypto.digest.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMapper roleMapper;

    @Override
    public PageResult<SysUser> pageQuery(UserPageDTO dto) {
        LambdaQueryWrapper<SysUser> wrapper = Wrappers.<SysUser>lambdaQuery()
                .eq(dto.getStatus() != null, SysUser::getStatus, dto.getStatus())
                .and(StrUtil.isNotBlank(dto.getKeyword()), w -> w
                        .like(SysUser::getUsername, dto.getKeyword())
                        .or().like(SysUser::getNickname, dto.getKeyword())
                        .or().like(SysUser::getPhone, dto.getKeyword()))
                .orderByDesc(SysUser::getCreateTime);
        Page<SysUser> page = page(new Page<>(dto.getCurrent(), dto.getSize()), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), page.getSize(), page.getCurrent());
    }

    @Override
    @Transactional
    public void create(UserFormDTO dto) {
        if (exists(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, dto.getUsername()))) {
            throw new BusinessException(ResultCode.USERNAME_EXISTS.getCode(),
                    ResultCode.USERNAME_EXISTS.getMessage());
        }
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(BCrypt.hashpw(dto.getPassword(), BCrypt.gensalt()));
        user.setNickname(dto.getNickname());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        save(user);
        if (dto.getRoleIds() != null && !dto.getRoleIds().isEmpty()) {
            assignRoles(user.getId(), dto.getRoleIds());
        }
    }

    @Override
    @Transactional
    public void update(Long id, UserFormDTO dto) {
        SysUser user = getById(id);
        if (user == null) throw new BusinessException(ResultCode.USER_NOT_FOUND.getCode(),
                ResultCode.USER_NOT_FOUND.getMessage());
        user.setNickname(dto.getNickname());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        if (dto.getStatus() != null) user.setStatus(dto.getStatus());
        if (StrUtil.isNotBlank(dto.getPassword())) {
            user.setPassword(BCrypt.hashpw(dto.getPassword(), BCrypt.gensalt()));
        }
        updateById(user);
        userRoleMapper.delete(Wrappers.<SysUserRole>lambdaQuery().eq(SysUserRole::getUserId, id));
        if (dto.getRoleIds() != null && !dto.getRoleIds().isEmpty()) {
            assignRoles(id, dto.getRoleIds());
        }
    }

    @Override
    public void delete(Long id) {
        removeById(id);
        userRoleMapper.delete(Wrappers.<SysUserRole>lambdaQuery().eq(SysUserRole::getUserId, id));
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        SysUser user = getById(id);
        if (user == null) throw new BusinessException(ResultCode.USER_NOT_FOUND.getCode(),
                ResultCode.USER_NOT_FOUND.getMessage());
        user.setStatus(status);
        updateById(user);
    }

    @Override
    public String resetPassword(Long id) {
        SysUser user = getById(id);
        if (user == null) throw new BusinessException(ResultCode.USER_NOT_FOUND.getCode(),
                ResultCode.USER_NOT_FOUND.getMessage());
        String newPwd = RandomUtil.randomString(12);
        user.setPassword(BCrypt.hashpw(newPwd, BCrypt.gensalt()));
        updateById(user);
        return newPwd;
    }

    @Override
    public Map<String, Object> getUserDetail(Long id) {
        SysUser user = getById(id);
        if (user == null) throw new BusinessException(ResultCode.USER_NOT_FOUND.getCode(),
                ResultCode.USER_NOT_FOUND.getMessage());
        List<Long> roleIds = userRoleMapper.selectList(
                        Wrappers.<SysUserRole>lambdaQuery().eq(SysUserRole::getUserId, id))
                .stream().map(SysUserRole::getRoleId).collect(Collectors.toList());
        Map<String, Object> map = new HashMap<>();
        map.put("user", user);
        map.put("roleIds", roleIds);
        return map;
    }

    private void assignRoles(Long userId, List<Long> roleIds) {
        List<SysUserRole> list = roleIds.stream().map(rid -> {
            SysUserRole ur = new SysUserRole();
            ur.setUserId(userId);
            ur.setRoleId(rid);
            return ur;
        }).collect(Collectors.toList());
        for (SysUserRole ur : list) userRoleMapper.insert(ur);
    }
}
