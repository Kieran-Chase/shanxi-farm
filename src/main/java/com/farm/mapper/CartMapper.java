package com.farm.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farm.entity.Cart;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;
@Mapper
public interface CartMapper extends BaseMapper<Cart> {
    @Select("SELECT c.id, c.quantity, c.product_id, p.name as product_name, p.price, p.cover_img, p.stock, p.farmer_id, u.real_name as farmer_name FROM cart c JOIN product p ON c.product_id = p.id JOIN sys_user u ON p.farmer_id = u.id WHERE c.user_id = #{userId} AND p.status = 1 ORDER BY c.create_time DESC")
    List<Map<String, Object>> getCartList(@Param("userId") Long userId);
}
