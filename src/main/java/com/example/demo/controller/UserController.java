package com.example.demo.controller;

import com.example.demo.dto.UserCreateRequest;
import com.example.demo.dto.UserResponse;
import com.example.demo.dto.UserUpdateRequest;
import com.example.demo.model.Result;
import com.example.demo.model.Role;
import com.example.demo.model.User;
import com.example.demo.service.UserService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 用户管理接口（RESTful）
 * <p>提供用户的增删改查操作，部分接口需要管理员权限</p>
 */
@RestController
@RequestMapping("/api/users")
@Validated
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /** 查询用户列表，支持关键字搜索和分页 */
    @GetMapping
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        List<User> users = (keyword != null && !keyword.isEmpty())
                ? userService.searchUsers(keyword)
                : userService.getAllUsers();
        
        // 计算总数
        int total = users.size();
        
        // 分页处理
        int start = (page - 1) * size;
        int end = Math.min(start + size, total);
        List<User> paginatedUsers = users.subList(start, end);
        
        List<UserResponse> responseList = paginatedUsers.stream()
                .map(this::toUserResponse)
                .collect(Collectors.toList());
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", responseList);
        result.put("total", total);
        
        return Result.success(result);
    }

    /** 根据 ID 查询用户详情 */
    @GetMapping("/{id}")
    public Result<UserResponse> getById(@PathVariable Long id) {
        Optional<User> userOpt = userService.getUserById(id);
        if (!userOpt.isPresent()) {
            return Result.error(404, "用户不存在");
        }
        return Result.success(toUserResponse(userOpt.get()));
    }

    /** 创建用户（仅管理员） */
    @PostMapping
    public Result<UserResponse> create(@Valid @RequestBody UserCreateRequest request, HttpServletRequest httpRequest) {
        User currentUser = getCurrentUser(httpRequest);
        if (!currentUser.isAdmin()) {
            return Result.error(403, "权限不足，仅管理员可操作");
        }
        Role role = parseRole(request.getRole(), Role.USER);
        try {
            User created = userService.createUser(request.getUsername(), request.getPassword(), request.getEmail(), role);
            return Result.success("创建成功", toUserResponse(created));
        } catch (IllegalArgumentException e) {
            return Result.error(400, e.getMessage());
        }
    }

    /** 更新用户信息（管理员可改任意用户，普通用户只能改自己） */
    @PutMapping("/{id}")
    public Result<UserResponse> update(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest request, HttpServletRequest httpRequest) {
        User currentUser = getCurrentUser(httpRequest);
        if (!currentUser.isAdmin() && !currentUser.getId().equals(id)) {
            return Result.error(403, "权限不足，只能修改自己的信息");
        }
        // 普通用户不能修改角色，保留原角色
        Role role;
        if (currentUser.isAdmin()) {
            role = parseRole(request.getRole(), null);
        } else {
            role = null;
        }
        if (role == null) {
            role = userService.getUserById(id).map(User::getRole).orElse(Role.USER);
        }
        try {
            Optional<User> updated = userService.updateUser(id, request.getUsername(), request.getEmail(), role);
            if (!updated.isPresent()) {
                return Result.error(404, "用户不存在");
            }
            return Result.success("更新成功", toUserResponse(updated.get()));
        } catch (IllegalArgumentException e) {
            return Result.error(400, e.getMessage());
        }
    }

    /** 删除用户（仅管理员，且不能删除自己） */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest httpRequest) {
        User currentUser = getCurrentUser(httpRequest);
        if (!currentUser.isAdmin()) {
            return Result.error(403, "权限不足，仅管理员可操作");
        }
        if (currentUser.getId().equals(id)) {
            return Result.error(400, "不能删除自己");
        }
        return userService.deleteUser(id)
                ? Result.success("删除成功", null)
                : Result.error(404, "用户不存在");
    }

    // ==================== 私有工具方法 ====================

    /** 从请求属性中获取当前登录用户 */
    private User getCurrentUser(HttpServletRequest request) {
        return (User) request.getAttribute("currentUser");
    }

    /** 安全解析角色字符串，解析失败返回默认值 */
    private Role parseRole(String roleStr, Role defaultRole) {
        if (roleStr == null) {
            return defaultRole;
        }
        try {
            return Role.valueOf(roleStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            return defaultRole;
        }
    }

    /** 将 User 转为前端视图对象（隐藏密码） */
    private UserResponse toUserResponse(User user) {
        return new UserResponse(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getRole().name()
        );
    }
}
