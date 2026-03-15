package com.farm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.farm.annotation.Log;
import com.farm.common.Result;
import com.farm.dto.UserUpdateDTO;
import com.farm.entity.User;
import com.farm.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {
    @Autowired private UserService userService;

    private Long currentUserId() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @GetMapping("/info")
    public Result<User> info() {
        return Result.ok(userService.getUserById(currentUserId()));
    }

    @PutMapping("/profile")
    @Log(module = "用户管理", operation = "更新个人信息")
    public Result<Void> updateProfile(@RequestBody UserUpdateDTO dto) {
        userService.updateProfile(currentUserId(), dto);
        return Result.ok();
    }

    @GetMapping("/list")
    public Result<IPage<User>> list(@RequestParam(defaultValue = "1") int page,
                                     @RequestParam(defaultValue = "10") int size,
                                     @RequestParam(required = false) Integer role,
                                     @RequestParam(required = false) Integer status) {
        return Result.ok(userService.getUserList(page, size, role, status));
    }

    @PutMapping("/audit/{id}")
    @Log(module = "用户管理", operation = "审核用户")
    public Result<Void> audit(@PathVariable Long id, @RequestBody Map body) {
        userService.auditUser(id, (Integer) body.get("status"));
        return Result.ok();
    }
}
