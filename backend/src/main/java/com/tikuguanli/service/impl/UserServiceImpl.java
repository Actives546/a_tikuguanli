package com.tikuguanli.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tikuguanli.dto.LoginDTO;
import com.tikuguanli.dto.PhoneLoginDTO;
import com.tikuguanli.dto.RegisterDTO;
import com.tikuguanli.dto.ResetPasswordDTO;
import com.tikuguanli.entity.Role;
import com.tikuguanli.entity.User;
import com.tikuguanli.mapper.MenuMapper;
import com.tikuguanli.mapper.RoleMapper;
import com.tikuguanli.mapper.UserMapper;
import com.tikuguanli.service.UserService;
import com.tikuguanli.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final StringRedisTemplate stringRedisTemplate;
    private final RoleMapper roleMapper;
    private final MenuMapper menuMapper;

    private static final String CAPTCHA_PREFIX = "captcha:";
    private static final String SMS_CODE_PREFIX = "sms:";

    @Override
    public Map<String, Object> login(LoginDTO loginDTO) {
        String captchaKey = CAPTCHA_PREFIX + loginDTO.getCaptchaKey();
        String cachedCaptcha = stringRedisTemplate.opsForValue().get(captchaKey);
        
        if (!StringUtils.hasText(cachedCaptcha) || !cachedCaptcha.equalsIgnoreCase(loginDTO.getCaptcha())) {
            throw new RuntimeException("验证码错误或已过期");
        }
        
        stringRedisTemplate.delete(captchaKey);

        User user = getByUsername(loginDTO.getUsername());
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }

        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }

        String token = jwtUtils.generateToken(user.getId());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", buildUserInfo(user));

        return result;
    }

    @Override
    public Map<String, Object> phoneLogin(PhoneLoginDTO phoneLoginDTO) {
        String smsKey = SMS_CODE_PREFIX + phoneLoginDTO.getPhone();
        String cachedCode = stringRedisTemplate.opsForValue().get(smsKey);

        if (!StringUtils.hasText(cachedCode) || !cachedCode.equals(phoneLoginDTO.getCode())) {
            throw new RuntimeException("验证码错误或已过期");
        }

        stringRedisTemplate.delete(smsKey);

        User user = getByPhone(phoneLoginDTO.getPhone());
        if (user == null) {
            throw new RuntimeException("手机号未注册");
        }

        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }

        String token = jwtUtils.generateToken(user.getId());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", buildUserInfo(user));

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterDTO registerDTO) {
        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            throw new RuntimeException("两次密码输入不一致");
        }

        if (getByUsername(registerDTO.getUsername()) != null) {
            throw new RuntimeException("用户名已存在");
        }

        if (getByPhone(registerDTO.getPhone()) != null) {
            throw new RuntimeException("手机号已被注册");
        }

        String smsKey = SMS_CODE_PREFIX + registerDTO.getPhone();
        String cachedCode = stringRedisTemplate.opsForValue().get(smsKey);

        if (!StringUtils.hasText(cachedCode) || !cachedCode.equals(registerDTO.getSmsCode())) {
            throw new RuntimeException("短信验证码错误或已过期");
        }

        stringRedisTemplate.delete(smsKey);

        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setPhone(registerDTO.getPhone());
        user.setNickname(registerDTO.getNickname());
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        user.setDeleted(0);

        save(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(ResetPasswordDTO resetPasswordDTO) {
        if (!resetPasswordDTO.getNewPassword().equals(resetPasswordDTO.getConfirmPassword())) {
            throw new RuntimeException("两次密码输入不一致");
        }

        User user = getByPhone(resetPasswordDTO.getPhone());
        if (user == null) {
            throw new RuntimeException("手机号未注册");
        }

        String smsKey = SMS_CODE_PREFIX + resetPasswordDTO.getPhone();
        String cachedCode = stringRedisTemplate.opsForValue().get(smsKey);

        if (!StringUtils.hasText(cachedCode) || !cachedCode.equals(resetPasswordDTO.getSmsCode())) {
            throw new RuntimeException("短信验证码错误或已过期");
        }

        stringRedisTemplate.delete(smsKey);

        user.setPassword(passwordEncoder.encode(resetPasswordDTO.getNewPassword()));
        user.setUpdateTime(LocalDateTime.now());
        updateById(user);
    }

    @Override
    public User getByUsername(String username) {
        return getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
                .eq(User::getDeleted, 0));
    }

    @Override
    public User getByPhone(String phone) {
        return getOne(new LambdaQueryWrapper<User>()
                .eq(User::getPhone, phone)
                .eq(User::getDeleted, 0));
    }

    @Override
    public List<String> getUserRoles(Long userId) {
        List<Role> roles = roleMapper.selectByUserId(userId);
        if (CollectionUtils.isEmpty(roles)) {
            return Collections.emptyList();
        }
        return roles.stream()
                .map(Role::getCode)
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getUserPermissions(Long userId) {
        return menuMapper.selectPermissionsByUserId(userId);
    }

    @Override
    public Map<String, Object> getUserInfoWithPermissions(Long userId) {
        User user = getById(userId);
        if (user == null) {
            return null;
        }

        Map<String, Object> userInfo = buildUserInfo(user);
        userInfo.put("roles", getUserRoles(userId));
        userInfo.put("permissions", getUserPermissions(userId));
        userInfo.put("status", user.getStatus());

        return userInfo;
    }

    private Map<String, Object> buildUserInfo(User user) {
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("nickname", user.getNickname());
        userInfo.put("phone", user.getPhone());
        userInfo.put("avatar", user.getAvatar());
        userInfo.put("roles", getUserRoles(user.getId()));
        userInfo.put("permissions", getUserPermissions(user.getId()));
        userInfo.put("status", user.getStatus());
        return userInfo;
    }
}
