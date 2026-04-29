package com.tikuguanli.config;

import com.tikuguanli.entity.User;
import com.tikuguanli.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "123456";

    @Override
    public void run(String... args) {
        try {
            initAdminUser();
        } catch (Exception e) {
            log.warn("初始化管理员用户失败: {}", e.getMessage());
        }
    }

    private void initAdminUser() {
        User existingAdmin = userService.getByUsername(ADMIN_USERNAME);
        
        if (existingAdmin != null) {
            log.info("管理员用户已存在，检查密码是否需要更新...");
            
            boolean passwordMatches = false;
            try {
                passwordMatches = passwordEncoder.matches(ADMIN_PASSWORD, existingAdmin.getPassword());
            } catch (Exception e) {
                log.warn("密码格式不正确，需要重新设置");
            }
            
            if (!passwordMatches) {
                log.info("更新管理员密码为: {}", ADMIN_PASSWORD);
                existingAdmin.setPassword(passwordEncoder.encode(ADMIN_PASSWORD));
                existingAdmin.setUpdateTime(LocalDateTime.now());
                userService.updateById(existingAdmin);
                log.info("管理员密码已更新，用户名: {}, 密码: {}", ADMIN_USERNAME, ADMIN_PASSWORD);
            } else {
                log.info("管理员用户密码正确，无需更新。用户名: {}, 密码: {}", ADMIN_USERNAME, ADMIN_PASSWORD);
            }
            return;
        }

        log.info("创建管理员用户...");
        User admin = new User();
        admin.setUsername(ADMIN_USERNAME);
        admin.setPassword(passwordEncoder.encode(ADMIN_PASSWORD));
        admin.setNickname("管理员");
        admin.setPhone("13800138000");
        admin.setStatus(1);
        admin.setCreateTime(LocalDateTime.now());
        admin.setUpdateTime(LocalDateTime.now());
        admin.setDeleted(0);
        
        userService.save(admin);
        
        log.info("========================================");
        log.info("管理员用户创建成功！");
        log.info("用户名: {}", ADMIN_USERNAME);
        log.info("密码: {}", ADMIN_PASSWORD);
        log.info("========================================");
    }
}
