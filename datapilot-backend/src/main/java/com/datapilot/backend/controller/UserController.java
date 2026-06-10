package com.datapilot.backend.controller;

import com.datapilot.backend.common.result.Result;
import com.datapilot.backend.common.utils.JwtUtils;
import com.datapilot.backend.model.entity.SysUser;
import com.datapilot.backend.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private SysUserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @PostMapping("/register")
    public Result<Void> register(@RequestBody RegisterRequest request) {
        // 检查用户名是否已存在
        if (userService.lambdaQuery().eq(SysUser::getUsername, request.getUsername()).exists()) {
            return Result.error("用户名已存在");
        }

        // 创建新用户
        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        userService.save(user);

        return Result.success();
    }

    @PostMapping("/login")
    public Result<String> login(@RequestBody LoginRequest request) {
        // 根据用户名查找用户
        SysUser user = userService.lambdaQuery().eq(SysUser::getUsername, request.getUsername()).one();
        
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return Result.error("用户名或密码错误");
        }

        // 生成JWT token
        String token = jwtUtils.generateToken(user.getId(),user.getUsername());
        return Result.success(token);
    }

    // 登录请求DTO
    public static class LoginRequest {
        private String username;
        private String password;

        // Getters and setters
        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }

    // 注册请求DTO
    public static class RegisterRequest {
        private String username;
        private String password;

        // Getters and setters
        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}