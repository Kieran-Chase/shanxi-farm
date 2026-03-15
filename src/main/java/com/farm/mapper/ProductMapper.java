package com.farm.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farm.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;
@Mapper
public interface ProductMapper extends BaseMapper<Product> {
    @Select("SELECT p.*, u.real_name as farmer_name, c.name as category_name FROM product p LEFT JOIN sys_user u ON p.farmer_id = u.id LEFT JOIN product_category c ON p.category_id = c.id WHERE p.id = #{id}")
    Map<String, Object> getProductDetail(@Param("id") Long id);
    @Select("SELECT c.name as name, SUM(p.sales) as value FROM product p JOIN product_category c ON p.category_id = c.id WHERE p.status = 1 GROUP BY c.name ORDER BY value DESC")
    List<Map<String, Object>> getSalesByCategory();
}
