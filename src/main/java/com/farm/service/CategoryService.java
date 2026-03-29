package com.farm.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.farm.entity.ProductCategory;
import com.farm.mapper.ProductCategoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CategoryService {
    @Autowired private ProductCategoryMapper categoryMapper;

    public List<ProductCategory> getCategoryList() {
        List<ProductCategory> all = categoryMapper.selectList(
            new LambdaQueryWrapper<ProductCategory>().eq(ProductCategory::getStatus, 1).orderByAsc(ProductCategory::getSortOrder));
        return buildTree(all);
    }

    private List<ProductCategory> buildTree(List<ProductCategory> all) {
        Map<Long, List<ProductCategory>> grouped = all.stream()
            .filter(c -> c.getParentId() != null && c.getParentId() != 0)
            .collect(Collectors.groupingBy(ProductCategory::getParentId));
        // 返回顶级分类，子分类通过额外字段返回（这里简化为平铺返回）
        return all;
    }

    public void addCategory(ProductCategory category) {
        if (category.getStatus() == null) category.setStatus(1);
        if (category.getSortOrder() == null) category.setSortOrder(0);
        categoryMapper.insert(category);
    }

    public void updateCategory(ProductCategory category) {
        categoryMapper.updateById(category);
    }

    public void deleteCategory(Long id) {
        Long children = categoryMapper.selectCount(
            new LambdaQueryWrapper<ProductCategory>().eq(ProductCategory::getParentId, id));
        if (children > 0) throw new RuntimeException("存在子分类，无法删除");
        categoryMapper.deleteById(id);
    }
}
