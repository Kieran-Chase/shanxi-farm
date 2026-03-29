package com.farm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.farm.annotation.Log;
import com.farm.common.Result;
import com.farm.dto.ProductDTO;
import com.farm.entity.Product;
import com.farm.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/product")
public class ProductController {
    @Autowired private ProductService productService;

    private Long currentUserId() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @GetMapping("/list")
    public Result<IPage<Product>> list(@RequestParam(defaultValue = "1") int page,
                                        @RequestParam(defaultValue = "10") int size,
                                        @RequestParam(required = false) Long categoryId,
                                        @RequestParam(required = false) String keyword,
                                        @RequestParam(required = false) Integer status) {
        return Result.ok(productService.getProductList(page, size, categoryId, keyword, status));
    }

    @GetMapping("/detail/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        return Result.ok(productService.getProductDetail(id));
    }

    @PostMapping("/add")
    @Log(module = "产品管理", operation = "添加产品")
    public Result<Void> add(@Valid @RequestBody ProductDTO dto) {
        productService.addProduct(currentUserId(), dto);
        return Result.ok();
    }

    @PutMapping("/update")
    @Log(module = "产品管理", operation = "更新产品")
    public Result<Void> update(@RequestBody ProductDTO dto) {
        productService.updateProduct(currentUserId(), dto);
        return Result.ok();
    }

    @DeleteMapping("/delete/{id}")
    @Log(module = "产品管理", operation = "删除产品")
    public Result<Void> delete(@PathVariable Long id) {
        productService.deleteProduct(currentUserId(), id);
        return Result.ok();
    }

    @PutMapping("/audit/{id}")
    @Log(module = "产品管理", operation = "审核产品")
    public Result<Void> audit(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        productService.auditProduct(id, body.get("status"));
        return Result.ok();
    }

    @GetMapping("/farmer")
    public Result<IPage<Product>> farmerProducts(@RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "10") int size) {
        return Result.ok(productService.getFarmerProducts(currentUserId(), page, size));
    }

    @GetMapping("/all")
    public Result<IPage<Product>> all(@RequestParam(defaultValue = "1") int page,
                                       @RequestParam(defaultValue = "10") int size,
                                       @RequestParam(required = false) Long categoryId,
                                       @RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) Integer status) {
        // 管理端接口：adminMode=true，不强制过滤 status=1，可查全部状态产品
        return Result.ok(productService.getProductList(page, size, categoryId, keyword, status, true));
    }
}
