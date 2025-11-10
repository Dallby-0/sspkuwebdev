package com.example.demo.app.controller;

import com.example.demo.app.entity.LoginRecord;
import com.example.demo.app.entity.User;
import com.example.demo.app.entity.UserRole;
import com.example.demo.app.mapper.LoginRecordMapper;
import com.example.demo.app.mapper.UserRoleMapper;
import com.example.demo.app.service.UserService;
import com.example.demo.app.vo.LoginRequest;
import com.example.demo.app.vo.LoginResponse;
import com.example.demo.app.vo.RegisterRequest;
import com.example.demo.common.ApiResponse;
import com.example.demo.common.JwtUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * 认证控制器，处理登录相关请求
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserService userService;

    @Autowired
    private LoginRecordMapper loginRecordMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserRoleMapper userRoleMapper;

    /**
     * 用户登录接口
     */
    @PostMapping("/login")
    public ApiResponse login(@RequestBody LoginRequest loginRequest, HttpServletRequest request) {
        try {
            logger.info("用户登录请求: 用户名 = {}", loginRequest.getUsername());
            
            // 检查用户是否存在
            User user = userService.findByUsername(loginRequest.getUsername());
            if (user == null) {
                logger.warn("用户不存在: {}", loginRequest.getUsername());
                recordLogin(null, request, 0, "用户不存在: " + loginRequest.getUsername());
                return ApiResponse.fail(401, "用户名或密码错误");
            }
            
            logger.info("找到用户: {}, 状态: {}, 登录失败次数: {}", 
                        user.getUsername(), user.getStatus(), user.getLoginAttempts());
            
            // 检查用户是否被锁定
            if (user.getStatus() == 0) {
                logger.warn("用户已被锁定: {}", user.getUsername());
                recordLogin(user.getId(), request, 0, "用户已被锁定");
                return ApiResponse.fail(403, "用户已被锁定，请联系管理员");
            }
            
            // 检查登录失败次数是否达到阈值（这里设置为5次）
            if (user.getLoginAttempts() != null && user.getLoginAttempts() >= 5) {
                // 锁定用户
                user.setStatus(0);
                userService.update(user);
                logger.warn("登录失败次数过多，用户已被锁定: {}", user.getUsername());
                recordLogin(user.getId(), request, 0, "登录失败次数过多，用户已被锁定");
                return ApiResponse.fail(403, "登录失败次数过多，用户已被锁定");
            }
            
            // 创建认证对象
            UsernamePasswordAuthenticationToken authenticationToken = 
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword());
            
            logger.info("准备执行认证");
            
            // 执行认证
            Authentication authentication = authenticationManager.authenticate(authenticationToken);
            
            logger.info("认证成功，设置安全上下文");
            
            // 设置安全上下文
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            // 更新用户登录信息
            user.setLastLoginTime(LocalDateTime.now());
            user.setLoginAttempts(0); // 重置登录失败次数
            userService.update(user);
            
            // 记录登录日志
            recordLogin(user.getId(), request, 1, "登录成功");
            
            logger.info("用户登录成功: {}", user.getUsername());
            
            // 准备JWT的Claims
            Map<String, Object> claims = new HashMap<>();
            claims.put("userId", user.getId());
            claims.put("username", user.getUsername());
            
            // 生成JWT token
            String jwt = jwtUtils.generateToken(user.getUsername(), claims);
            
            // 准备登录响应
            LoginResponse loginResponse = new LoginResponse();
            loginResponse.setToken(jwt);
            loginResponse.setId(user.getId());
            loginResponse.setUsername(user.getUsername());
            loginResponse.setNickname(user.getNickname());
            loginResponse.setEmail(user.getEmail());
            loginResponse.setAvatar(user.getAvatar());
            loginResponse.setStatus(user.getStatus());
            loginResponse.setLastLoginTime(user.getLastLoginTime());
            loginResponse.setPermissions(userService.getUserPermissions(user.getId()));
            
            // 返回登录成功响应
            return ApiResponse.success(loginResponse);
        } catch (Exception e) {
            // 认证失败，记录错误日志
            logger.error("登录失败: " + e.getMessage(), e);
            User user = userService.findByUsername(loginRequest.getUsername());
            if (user != null) {
                // 更新登录失败次数
                user.setLoginAttempts(user.getLoginAttempts() != null ? user.getLoginAttempts() + 1 : 1);
                userService.update(user);
                logger.warn("用户登录失败，更新失败次数: {}, 当前次数: {}", 
                           user.getUsername(), user.getLoginAttempts());
                recordLogin(user.getId(), request, 0, "密码错误");
            } else {
                recordLogin(null, request, 0, "用户不存在: " + loginRequest.getUsername());
            }
            return ApiResponse.fail(401, "用户名或密码错误");
        }
    }

    /**
     * 用户注册接口
     */
    @PostMapping("/register")
    public ApiResponse register(@RequestBody RegisterRequest registerRequest) {
        try {
            // 检查用户名是否已存在
            User existingUser = userService.findByUsername(registerRequest.getUsername());
            if (existingUser != null) {
                return ApiResponse.fail(400, "用户名已存在");
            }
            
            // 创建新用户
            User newUser = new User();
            newUser.setUsername(registerRequest.getUsername());
            // 使用BCrypt加密密码
            newUser.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
            newUser.setNickname(registerRequest.getUsername()); // 默认使用用户名作为昵称
            newUser.setEmail(registerRequest.getUsername() + "@example.com"); // 默认邮箱
            newUser.setStatus(1); // 设置状态为正常
            newUser.setLoginAttempts(0);
            newUser.setCreateTime(LocalDateTime.now());
            newUser.setUpdateTime(LocalDateTime.now());
            
            // 保存用户
            boolean result = userService.create(newUser);
            if (result) {
                // 注册成功后，为用户分配默认角色（role_id=2）
                User savedUser = userService.findByUsername(newUser.getUsername());
                if (savedUser != null) {
                    UserRole userRole = new UserRole(savedUser.getId(), 2L);
                    userRoleMapper.insert(userRole);
                    logger.info("为用户 {} 分配默认角色成功，角色ID: {}", savedUser.getUsername(), 2L);
                }
                
                return ApiResponse.success("注册成功");
            } else {
                return ApiResponse.fail(500, "注册失败，请稍后重试");
            }
        } catch (Exception e) {
            return ApiResponse.fail(500, "注册失败：" + e.getMessage());
        }
    }

    /**
     * 记录登录日志
     */
    private void recordLogin(Long userId, HttpServletRequest request, Integer status, String message) {
        // 如果userId为null，则不记录登录日志
        if (userId == null) {
            logger.info("用户不存在，不记录登录日志: {}", message);
            return;
        }
        
        LoginRecord loginRecord = new LoginRecord();
        loginRecord.setUserId(userId);
        loginRecord.setLoginTime(LocalDateTime.now());
        loginRecord.setLoginIp(getClientIp(request));
        loginRecord.setUserAgent(request.getHeader("User-Agent"));
        loginRecord.setStatus(status);
        loginRecord.setMessage(message);
        loginRecordMapper.insert(loginRecord);
    }

    /**
     * 获取客户端IP地址
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 如果有多个IP地址，取第一个（通常是客户端真实IP）
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}