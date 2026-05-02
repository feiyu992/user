package com.example.demo.controller;

import com.example.demo.dto.RegisterRequest;
import com.example.demo.dto.UserResponse;
import com.example.demo.model.Result;
import com.example.demo.model.Role;
import com.example.demo.model.User;
import com.example.demo.service.UserService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

/**
 * 认证接口
 * <p>处理用户登录、注册、退出和获取当前用户信息</p>
 */
@RestController
@RequestMapping("/api/auth")
@Validated
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /** 用户登录 */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        if (username == null || password == null) {
            return Result.error(400, "用户名和密码不能为空");
        }
        Map<String, Object> data = userService.login(username, password);
        if (data == null) {
            return Result.error(401, "用户名或密码错误");
        }
        return Result.success("登录成功", data);
    }

    /** 用户注册（默认角色为普通用户） */
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterRequest request) {
        try {
            userService.createUser(request.getUsername(), request.getPassword(), request.getEmail(), Role.USER);
            return Result.success("注册成功", null);
        } catch (IllegalArgumentException e) {
            return Result.error(400, e.getMessage());
        }
    }

    /** 用户退出 */
    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        userService.logout((String) request.getAttribute("token"));
        return Result.success("已退出登录", null);
    }

    /** 获取当前登录用户信息 */
    @GetMapping("/info")
    public Result<UserResponse> currentUser(HttpServletRequest request) {
        User user = (User) request.getAttribute("currentUser");
        if (user == null) {
            return Result.error(401, "未登录");
        }
        return Result.success(toUserResponse(user));
    }

    private UserResponse toUserResponse(User user) {
        return new UserResponse(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getRole().name()
        );
    }
}
