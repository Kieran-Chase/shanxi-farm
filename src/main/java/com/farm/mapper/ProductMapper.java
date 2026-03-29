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

    @Select("SELECT p.*, u.real_name as farmer_name, c.name as category_name " +
            "FROM product p " +
            "LEFT JOIN sys_user u ON p.farmer_id = u.id " +
            "LEFT JOIN product_category c ON p.category_id = c.id " +
            "WHERE p.id = #{id}")
    Map<String, Object> getProductDetail(@Param("id") Long id);

    /**
     * 按分类统计销量（用于词云/分类销售图）
     */
    @Select("SELECT c.name as name, SUM(p.sales) as value " +
            "FROM product p JOIN product_category c ON p.category_id = c.id " +
            "WHERE p.status = 1 GROUP BY c.id, c.name ORDER BY value DESC")
    List<Map<String, Object>> getSalesByCategory();

    /**
     * 管理端：全平台销量 TOP10 产品排行
     * 返回字段：product_name, farmer_name, sales, total_amount
     */
    @Select("SELECT p.name as product_name, u.real_name as farmer_name, p.sales, " +
            "ROUND(p.sales * p.price, 2) as total_amount " +
            "FROM product p JOIN sys_user u ON p.farmer_id = u.id " +
            "WHERE p.status = 1 ORDER BY p.sales DESC LIMIT 10")
    List<Map<String, Object>> getTopProducts();

    /**
     * 农户端：自己名下销量 TOP5 产品
     */
    @Select("SELECT p.name as product_name, p.sales, ROUND(p.sales * p.price, 2) as total_amount " +
            "FROM product p WHERE p.farmer_id = #{farmerId} AND p.status = 1 " +
            "ORDER BY p.sales DESC LIMIT 5")
    List<Map<String, Object>> getFarmerTopProducts(@Param("farmerId") Long farmerId);
}
