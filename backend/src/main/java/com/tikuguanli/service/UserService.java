package com.tikuguanli.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tikuguanli.dto.LoginDTO;
import com.tikuguanli.dto.PhoneLoginDTO;
import com.tikuguanli.dto.RegisterDTO;
import com.tikuguanli.dto.ResetPasswordDTO;
import com.tikuguanli.entity.User;

import java.util.List;
import java.util.Map;

public interface UserService extends IService<User> {

    Map<String, Object> login(LoginDTO loginDTO);

    Map<String, Object> phoneLogin(PhoneLoginDTO phoneLoginDTO);

    void register(RegisterDTO registerDTO);

    void resetPassword(ResetPasswordDTO resetPasswordDTO);

    User getByUsername(String username);

    User getByPhone(String phone);

    List<String> getUserRoles(Long userId);

    List<String> getUserPermissions(Long userId);

    Map<String, Object> getUserInfoWithPermissions(Long userId);
}
