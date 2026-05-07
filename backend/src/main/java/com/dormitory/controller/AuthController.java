package com.dormitory.controller;

import com.dormitory.common.Result;
import com.dormitory.dto.LoginRequest;
import com.dormitory.dto.PasswordRequest;
import com.dormitory.entity.User;
import com.dormitory.service.UserService;
import com.dormitory.util.JwtUtil;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthController(UserService userService, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public Result<?> login(@Valid @RequestBody LoginRequest request) {
        logger.info("用户登录请求: {}", request.getUsername());

        User user = userService.getByUsername(request.getUsername());
        if (user == null) {
            return Result.error("用户名或密码错误");
        }
        if (user.getStatus() == 0) {
            return Result.error("该账户已被禁用，请联系管理员");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return Result.error("用户名或密码错误");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userId", user.getId());
        data.put("username", user.getUsername());
        data.put("realName", user.getRealName());
        data.put("role", user.getRole());

        logger.info("用户{}登录成功", user.getUsername());
        return Result.success("登录成功", data);
    }

    @PostMapping("/register")
    public Result<?> register(@Valid @RequestBody User user) {
        logger.info("用户注册请求: {}", user.getUsername());

        if (userService.checkUsernameExists(user.getUsername())) {
            return Result.error("用户名已存在");
        }

        if (user.getEmail() != null && !user.getEmail().isEmpty()) {
            if (!user.getEmail().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
                return Result.error("邮箱格式不正确");
            }
        }
        if (user.getPhone() != null && !user.getPhone().isEmpty()) {
            if (!user.getPhone().matches("^1[3-9]\\d{9}$")) {
                return Result.error("手机号格式不正确");
            }
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("USER");
        user.setStatus(1);
        userService.save(user);

        logger.info("用户{}注册成功", user.getUsername());
        return Result.success("注册成功");
    }

    @GetMapping("/info")
    public Result<?> getUserInfo() {
        Long userId = getCurrentUserId();
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error(401, "用户不存在");
        }
        return Result.success(user);
    }

    @PutMapping("/profile")
    public Result<?> updateProfile(@RequestBody User user) {
        Long userId = getCurrentUserId();
        User existingUser = userService.getById(userId);
        if (existingUser == null) {
            return Result.error("用户不存在");
        }

        if (user.getEmail() != null && !user.getEmail().isEmpty()) {
            if (!user.getEmail().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
                return Result.error("邮箱格式不正确");
            }
        }
        if (user.getPhone() != null && !user.getPhone().isEmpty()) {
            if (!user.getPhone().matches("^1[3-9]\\d{9}$")) {
                return Result.error("手机号格式不正确");
            }
        }

        existingUser.setRealName(user.getRealName());
        existingUser.setEmail(user.getEmail());
        existingUser.setPhone(user.getPhone());
        userService.updateById(existingUser);

        logger.info("用户ID={}更新个人信息成功", userId);
        return Result.success("个人信息更新成功", existingUser);
    }

    @PutMapping("/password")
    public Result<?> changePassword(@Valid @RequestBody PasswordRequest request) {
        Long userId = getCurrentUserId();
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            return Result.error("旧密码不正确");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userService.updateById(user);

        logger.info("用户ID={}修改密码成功", userId);
        return Result.success("密码修改成功");
    }

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (Long) authentication.getPrincipal();
    }
}
