package com.farm.controller;

import com.farm.common.Result;
import com.farm.config.JwtUtil;
import com.farm.entity.UserAddress;
import com.farm.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/address")
public class AddressController {
    @Autowired
    private AddressService addressService;
    @Autowired
    private JwtUtil jwtUtil;

    private Long getCurrentUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return jwtUtil.getUserId(token);
    }

    @GetMapping("/list")
    public Result getMyAddresses(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        List<UserAddress> list = addressService.getMyAddresses(userId);
        return Result.ok(list);
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        UserAddress address = addressService.getById(id);
        return Result.ok(address);
    }

    @PostMapping("/add")
    public Result addAddress(@RequestBody UserAddress address, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        address.setUserId(userId);
        addressService.addAddress(address);
        return Result.ok();
    }

    @PutMapping("/update")
    public Result updateAddress(@RequestBody UserAddress address, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        address.setUserId(userId);
        addressService.updateAddress(address);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result deleteAddress(@PathVariable Long id) {
        addressService.deleteAddress(id);
        return Result.ok();
    }

    @PutMapping("/setDefault/{id}")
    public Result setDefault(@PathVariable Long id, HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        addressService.setDefault(id, userId);
        return Result.ok();
    }
}
