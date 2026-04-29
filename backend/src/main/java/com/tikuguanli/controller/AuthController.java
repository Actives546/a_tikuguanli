package com.tikuguanli.controller;

import com.tikuguanli.common.Result;
import com.tikuguanli.dto.LoginDTO;
import com.tikuguanli.dto.PhoneLoginDTO;
import com.tikuguanli.dto.RegisterDTO;
import com.tikuguanli.dto.ResetPasswordDTO;
import com.tikuguanli.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginDTO loginDTO) {
        Map<String, Object> result = userService.login(loginDTO);
        return Result.success("登录成功", result);
    }

    @PostMapping("/phone-login")
    public Result<Map<String, Object>> phoneLogin(@Valid @RequestBody PhoneLoginDTO phoneLoginDTO) {
        Map<String, Object> result = userService.phoneLogin(phoneLoginDTO);
        return Result.success("登录成功", result);
    }

    @PostMapping("/register")
    public Result<String> register(@Valid @RequestBody RegisterDTO registerDTO) {
        userService.register(registerDTO);
        return Result.success("注册成功");
    }

    @PostMapping("/reset-password")
    public Result<String> resetPassword(@Valid @RequestBody ResetPasswordDTO resetPasswordDTO) {
        userService.resetPassword(resetPasswordDTO);
        return Result.success("密码重置成功");
    }

    @GetMapping("/user-info")
    public Result<Map<String, Object>> getUserInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> userInfo = userService.getUserInfoWithPermissions(userId);

        if (userInfo == null) {
            return Result.error(401, "用户不存在");
        }

        return Result.success(userInfo);
    }

    @PostMapping("/logout")
    public Result<String> logout() {
        return Result.success("退出成功");
    }
}
