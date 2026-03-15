package com.farm.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.farm.entity.Cart;
import com.farm.mapper.CartMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class CartService {
    @Autowired private CartMapper cartMapper;

    public List<Map<String, Object>> getCartList(Long userId) {
        return cartMapper.getCartList(userId);
    }

    public void addToCart(Long userId, Long productId, Integer quantity) {
        Cart existing = cartMapper.selectOne(new LambdaQueryWrapper<Cart>()
            .eq(Cart::getUserId, userId).eq(Cart::getProductId, productId));
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + quantity);
            cartMapper.updateById(existing);
        } else {
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setProductId(productId);
            cart.setQuantity(quantity);
            cartMapper.insert(cart);
        }
    }

    public void updateCartItem(Long id, Integer quantity) {
        Cart cart = cartMapper.selectById(id);
        if (cart == null) throw new RuntimeException("购物车项不存在");
        cart.setQuantity(quantity);
        cartMapper.updateById(cart);
    }

    public void deleteCartItem(Long id) {
        cartMapper.deleteById(id);
    }

    public long getCartCount(Long userId) {
        return cartMapper.selectCount(new LambdaQueryWrapper<Cart>().eq(Cart::getUserId, userId));
    }
}
