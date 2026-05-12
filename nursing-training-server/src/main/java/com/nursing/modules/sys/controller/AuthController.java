package com.nursing.modules.sys.controller;

import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import com.nursing.common.enums.ResultCode;
import com.nursing.common.exception.BusinessException;
import com.nursing.common.vo.ApiResult;
import com.nursing.modules.sys.dto.LoginDTO;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.nursing.modules.sys.entity.SysUser;
import com.nursing.modules.sys.entity.SysUserRole;
import com.nursing.modules.sys.mapper.SysUserRoleMapper;
import com.nursing.modules.sys.service.SysMenuService;
import com.nursing.modules.sys.service.SysUserService;
import com.nursing.modules.sys.vo.LoginVO;
import com.nursing.modules.sys.vo.RouterVO;
import com.nursing.modules.sys.vo.UserInfoVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "认证")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final SysUserService userService;
    private final SysMenuService menuService;
    private final SysUserRoleMapper userRoleMapper;

    @Operation(summary = "护士注册")
    @PostMapping("/register")
    public ApiResult<Void> register(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        String nickname = body.get("nickname");
        String email = body.get("email");
        String phone = body.get("phone");
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return ApiResult.fail(400, "用户名和密码不能为空");
        }
        if (userService.count(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, username)) > 0) {
            return ApiResult.fail(ResultCode.USERNAME_EXISTS.getCode(), ResultCode.USERNAME_EXISTS.getMessage());
        }
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(cn.hutool.crypto.digest.BCrypt.hashpw(password, cn.hutool.crypto.digest.BCrypt.gensalt()));
        user.setNickname(nickname != null && !nickname.isBlank() ? nickname : username);
        user.setEmail(email);
        user.setPhone(phone);
        user.setStatus(1);
        userService.save(user);
        SysUserRole ur = new SysUserRole();
        ur.setUserId(user.getId());
        ur.setRoleId(3L);
        userRoleMapper.insert(ur);
        return ApiResult.ok();
    }

    @Operation(summary = "登录")
    @PostMapping("/login")
    public ApiResult<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        SysUser user = userService.getOne(
                Wrappers.<SysUser>lambdaQuery()
                        .eq(SysUser::getUsername, dto.getUsername()));
        if (user == null || !cn.hutool.crypto.digest.BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
            return ApiResult.fail(ResultCode.PASSWORD_ERROR.getCode(), ResultCode.PASSWORD_ERROR.getMessage());
        }
        if (user.getStatus() == 0) {
            return ApiResult.fail(403, "账号已被禁用");
        }
        StpUtil.login(user.getId());
        SaTokenInfo tokenInfo = StpUtil.getTokenInfo();
        List<String> permissions = StpUtil.getPermissionList();
        List<String> roles = StpUtil.getRoleList();
        UserInfoVO userInfo = UserInfoVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .roles(roles)
                .permissions(permissions)
                .build();
        return ApiResult.ok(LoginVO.builder().token(tokenInfo.getTokenValue()).userInfo(userInfo).build());
    }

    @Operation(summary = "登出")
    @PostMapping("/logout")
    public ApiResult<Void> logout() {
        StpUtil.logout();
        return ApiResult.ok();
    }

    @Operation(summary = "当前用户信息")
    @GetMapping("/userinfo")
    public ApiResult<UserInfoVO> userinfo() {
        long userId = StpUtil.getLoginIdAsLong();
        SysUser user = userService.getById(userId);
        List<String> permissions = StpUtil.getPermissionList();
        List<String> roles = StpUtil.getRoleList();
        return ApiResult.ok(UserInfoVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .roles(roles)
                .permissions(permissions)
                .build());
    }

    @Operation(summary = "获取路由")
    @GetMapping("/routers")
    public ApiResult<List<RouterVO>> routers() {
        long userId = StpUtil.getLoginIdAsLong();
        return ApiResult.ok(menuService.getRouters(userId));
    }

    @Operation(summary = "个人信息详情")
    @GetMapping("/profile")
    public ApiResult<Map<String, Object>> profile() {
        long userId = StpUtil.getLoginIdAsLong();
        SysUser user = userService.getById(userId);
        Map<String, Object> data = new HashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());
        data.put("email", user.getEmail());
        data.put("phone", user.getPhone());
        data.put("avatar", user.getAvatar());
        data.put("level", user.getLevel());
        data.put("department", user.getDepartment());
        data.put("createTime", user.getCreateTime());
        data.put("roles", StpUtil.getRoleList());
        return ApiResult.ok(data);
    }

    @Operation(summary = "修改个人信息")
    @PutMapping("/profile")
    public ApiResult<Void> updateProfile(@RequestBody Map<String, String> body) {
        long userId = StpUtil.getLoginIdAsLong();
        SysUser user = userService.getById(userId);
        if (body.containsKey("nickname")) user.setNickname(body.get("nickname"));
        if (body.containsKey("email")) user.setEmail(body.get("email"));
        if (body.containsKey("phone")) user.setPhone(body.get("phone"));
        if (body.containsKey("level")) user.setLevel(body.get("level"));
        if (body.containsKey("department")) user.setDepartment(body.get("department"));
        userService.updateById(user);
        return ApiResult.ok();
    }

    @Operation(summary = "上传头像")
    @PostMapping("/avatar")
    public ApiResult<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        long userId = StpUtil.getLoginIdAsLong();
        try {
            String ext = file.getOriginalFilename();
            ext = ext != null && ext.contains(".") ? ext.substring(ext.lastIndexOf(".")) : ".png";
            String filename = "avatar_" + userId + "_" + System.currentTimeMillis() + ext;
            java.io.File dest = new java.io.File("uploads/avatars/" + filename);
            dest.getParentFile().mkdirs();
            file.transferTo(dest);
            String url = "/uploads/avatars/" + filename;
            SysUser user = userService.getById(userId);
            user.setAvatar(url);
            userService.updateById(user);
            return ApiResult.ok("上传成功", url);
        } catch (Exception e) {
            return ApiResult.fail(500, "上传失败: " + e.getMessage());
        }
    }

    @Operation(summary = "修改密码")
    @PutMapping("/password")
    public ApiResult<Void> changePassword(@RequestBody Map<String, String> body) {
        long userId = StpUtil.getLoginIdAsLong();
        String oldPassword = body.get("oldPassword");
        String newPassword = body.get("newPassword");
        if (oldPassword == null || newPassword == null || newPassword.length() < 6) {
            return ApiResult.fail(400, "密码不能为空且新密码至少6位");
        }
        SysUser user = userService.getById(userId);
        if (!cn.hutool.crypto.digest.BCrypt.checkpw(oldPassword, user.getPassword())) {
            return ApiResult.fail(ResultCode.PASSWORD_ERROR.getCode(), "旧密码错误");
        }
        user.setPassword(cn.hutool.crypto.digest.BCrypt.hashpw(newPassword, cn.hutool.crypto.digest.BCrypt.gensalt()));
        userService.updateById(user);
        return ApiResult.ok();
    }
}
