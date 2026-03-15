package com.farm.controller;

import com.farm.common.Result;
import com.farm.entity.ProductCategory;
import com.farm.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/category")
public class CategoryController {
    @Autowired private CategoryService categoryService;

    @GetMapping("/list")
    public Result<List<ProductCategory>> list() {
        return Result.ok(categoryService.getCategoryList());
    }

    @PostMapping("/add")
    public Result<Void> add(@RequestBody ProductCategory category) {
        categoryService.addCategory(category);
        return Result.ok();
    }

    @PutMapping("/update")
    public Result<Void> update(@RequestBody ProductCategory category) {
        categoryService.updateCategory(category);
        return Result.ok();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return Result.ok();
    }
}
