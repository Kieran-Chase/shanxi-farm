package com.farm.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farm.dto.UserUpdateDTO;
import com.farm.entity.User;
import com.farm.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class UserService {
    @Autowired private UserMapper userMapper;
    @Autowired private PasswordEncoder passwordEncoder;

    public User getUserById(Long id) {
        User user = userMapper.selectById(id);
        if (user != null) user.setPassword(null);
        return user;
    }

    public void updateProfile(Long userId, UserUpdateDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new RuntimeException("用户不存在");
        if (StringUtils.hasText(dto.getNewPassword())) {
            if (!StringUtils.hasText(dto.getOldPassword())) throw new RuntimeException("请输入原密码");
            if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) throw new RuntimeException("原密码错误");
            user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        }
        if (dto.getRealName() != null) user.setRealName(dto.getRealName());
        if (dto.getPhone() != null) user.setPhone(dto.getPhone());
        if (dto.getEmail() != null) user.setEmail(dto.getEmail());
        if (dto.getAvatar() != null) user.setAvatar(dto.getAvatar());
        if (dto.getAddress() != null) user.setAddress(dto.getAddress());
        if (dto.getDescription() != null) user.setDescription(dto.getDescription());
        userMapper.updateById(user);
    }

    public IPage<User> getUserList(int page, int size, Integer role, Integer status) {
        LambdaQueryWrapper<User> qw = new LambdaQueryWrapper<>();
        if (role != null) qw.eq(User::getRole, role);
        if (status != null) qw.eq(User::getStatus, status);
        qw.orderByDesc(User::getCreateTime);
        IPage<User> result = userMapper.selectPage(new Page<>(page, size), qw);
        result.getRecords().forEach(u -> u.setPassword(null));
        return result;
    }

    public void auditUser(Long id, Integer status) {
        User user = userMapper.selectById(id);
        if (user == null) throw new RuntimeException("用户不存在");
        user.setStatus(status);
        userMapper.updateById(user);
    }
}
