package com.farm.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farm.dto.ProductDTO;
import com.farm.entity.Product;
import com.farm.mapper.ProductMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

@Service
public class ProductService {
    @Autowired private ProductMapper productMapper;

    /**
     * 通用产品列表查询
     * @param adminMode true=管理端（不强制过滤 status=1），false=买家端（默认只查已上架）
     */
    public IPage<Product> getProductList(int page, int size, Long categoryId, String keyword, Integer status, boolean adminMode) {
        LambdaQueryWrapper<Product> qw = new LambdaQueryWrapper<>();
        if (categoryId != null) qw.eq(Product::getCategoryId, categoryId);
        if (StringUtils.hasText(keyword)) qw.like(Product::getName, keyword);
        if (status != null) {
            qw.eq(Product::getStatus, status);
        } else if (!adminMode) {
            // 买家端不传 status 时，默认只展示已上架（status=1）
            qw.eq(Product::getStatus, 1);
        }
        // adminMode=true 且 status=null 时不加 status 条件，查全部
        qw.orderByDesc(Product::getCreateTime);
        return productMapper.selectPage(new Page<>(page, size), qw);
    }

    /** 买家端/公开接口：默认只查已上架产品 */
    public IPage<Product> getProductList(int page, int size, Long categoryId, String keyword, Integer status) {
        return getProductList(page, size, categoryId, keyword, status, false);
    }

    public Map<String, Object> getProductDetail(Long id) {
        return productMapper.getProductDetail(id);
    }

    public void addProduct(Long farmerId, ProductDTO dto) {
        Product p = new Product();
        BeanUtils.copyProperties(dto, p);
        p.setFarmerId(farmerId);
        p.setStatus(0); // 待审核
        p.setSales(0);
        productMapper.insert(p);
    }

    public void updateProduct(Long farmerId, ProductDTO dto) {
        Product p = productMapper.selectById(dto.getId());
        if (p == null) throw new RuntimeException("产品不存在");
        if (!p.getFarmerId().equals(farmerId)) throw new RuntimeException("无权修改");
        if (dto.getName() != null) p.setName(dto.getName());
        if (dto.getCategoryId() != null) p.setCategoryId(dto.getCategoryId());
        if (dto.getDescription() != null) p.setDescription(dto.getDescription());
        if (dto.getOrigin() != null) p.setOrigin(dto.getOrigin());
        if (dto.getPrice() != null) p.setPrice(dto.getPrice());
        if (dto.getUnit() != null) p.setUnit(dto.getUnit());
        if (dto.getStock() != null) p.setStock(dto.getStock());
        if (dto.getCoverImg() != null) p.setCoverImg(dto.getCoverImg());
        if (dto.getImages() != null) p.setImages(dto.getImages());
        productMapper.updateById(p);
    }

    public void deleteProduct(Long farmerId, Long id) {
        Product p = productMapper.selectById(id);
        if (p == null) throw new RuntimeException("产品不存在");
        if (!p.getFarmerId().equals(farmerId)) throw new RuntimeException("无权删除");
        productMapper.deleteById(id);
    }

    public void auditProduct(Long id, Integer status) {
        Product p = productMapper.selectById(id);
        if (p == null) throw new RuntimeException("产品不存在");
        p.setStatus(status);
        productMapper.updateById(p);
    }

    public IPage<Product> getFarmerProducts(Long farmerId, int page, int size) {
        LambdaQueryWrapper<Product> qw = new LambdaQueryWrapper<>();
        qw.eq(Product::getFarmerId, farmerId).orderByDesc(Product::getCreateTime);
        return productMapper.selectPage(new Page<>(page, size), qw);
    }

    public List<Map<String, Object>> getSalesByCategory() {
        return productMapper.getSalesByCategory();
    }
}