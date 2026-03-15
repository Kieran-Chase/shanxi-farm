package com.farm.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.farm.entity.UserAddress;
import com.farm.mapper.UserAddressMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AddressService {
    @Autowired
    private UserAddressMapper addressMapper;

    public List<UserAddress> getMyAddresses(Long userId) {
        return addressMapper.selectList(new LambdaQueryWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId)
                .orderByDesc(UserAddress::getIsDefault)
                .orderByDesc(UserAddress::getCreateTime));
    }

    public UserAddress getById(Long id) {
        return addressMapper.selectById(id);
    }

    @Transactional
    public void addAddress(UserAddress address) {
        // 如果设置为默认地址，先取消其他默认地址
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            addressMapper.update(null, new LambdaUpdateWrapper<UserAddress>()
                    .eq(UserAddress::getUserId, address.getUserId())
                    .set(UserAddress::getIsDefault, 0));
        }
        addressMapper.insert(address);
    }

    @Transactional
    public void updateAddress(UserAddress address) {
        // 如果设置为默认地址，先取消其他默认地址
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            addressMapper.update(null, new LambdaUpdateWrapper<UserAddress>()
                    .eq(UserAddress::getUserId, address.getUserId())
                    .ne(UserAddress::getId, address.getId())
                    .set(UserAddress::getIsDefault, 0));
        }
        addressMapper.updateById(address);
    }

    public void deleteAddress(Long id) {
        addressMapper.deleteById(id);
    }

    @Transactional
    public void setDefault(Long id, Long userId) {
        // 先取消所有默认地址
        addressMapper.update(null, new LambdaUpdateWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId)
                .set(UserAddress::getIsDefault, 0));
        // 设置当前地址为默认
        UserAddress address = new UserAddress();
        address.setId(id);
        address.setIsDefault(1);
        addressMapper.updateById(address);
    }
}
