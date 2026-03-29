package com.farm.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.farm.config.JwtUtil;
import com.farm.dto.LoginDTO;
import com.farm.dto.RegisterDTO;
import com.farm.entity.User;
import com.farm.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {
    @Autowired private UserMapper userMapper;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private PasswordEncoder passwordEncoder;

    public Map<String, Object> login(LoginDTO dto) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername()));
        if (user == null) throw new RuntimeException("用户不存在");
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) throw new RuntimeException("密码错误");
        // 校验前端选择的身份与数据库中的角色是否一致
        if (!user.getRole().equals(dto.getRole())) throw new RuntimeException("选择的登录身份与账号不匹配");
        if (user.getStatus() != null && user.getStatus() == 0) throw new RuntimeException("账号已被禁用");
        if (user.getStatus() != null && user.getStatus() == 2) throw new RuntimeException("账号待审核，请等待管理员审核");
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        user.setPassword(null);
        result.put("user", user);
        return result;
    }

    public void register(RegisterDTO dto) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername()));
        if (count > 0) throw new RuntimeException("用户名已存在");
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setRole(dto.getRole());
        user.setAddress(dto.getAddress());
        user.setDescription(dto.getDescription());
        user.setStatus(dto.getRole() == 1 ? 2 : 1); // 农户需审核，买家直接激活
        userMapper.insert(user);
    }
}
