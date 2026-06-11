package com.example.order.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.order.common.PageResult;
import com.example.order.common.Result;
import com.example.order.entity.Product;
import com.example.order.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 商品 CRUD 接口 (RESTful 规范)
 *
 * POST   /products/add      添加商品
 * PUT    /products/update    更新商品
 * DELETE /products/delete/{id} 删除商品
 * GET    /products/{id}      查询商品详情
 * GET    /products/query     分页查询商品列表
 */
@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /**
     * 添加商品
     * POST /products/add
     * Body: { "name": "...", "price": 99.00, "stock": 100, "category": "..." }
     */
    @PostMapping("/add")
    public Result<Product> add(@RequestBody Product product) {
        Product saved = productService.addProduct(product);
        return Result.success("添加成功", saved);
    }

    /**
     * 更新商品
     * PUT /products/update
     * Body: { "id": 1, "name": "...", "price": 88.00 }
     */
    @PutMapping("/update")
    public Result<Void> update(@RequestBody Product product) {
        try {
            boolean ok = productService.updateProduct(product);
            return ok ? Result.success("更新成功", null) : Result.error("更新失败");
        } catch (IllegalArgumentException e) {
            return Result.badRequest(e.getMessage());
        } catch (RuntimeException e) {
            return Result.notFound(e.getMessage());
        }
    }

    /**
     * 删除商品 (逻辑删除)
     * DELETE /products/delete/{id}
     */
    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        try {
            boolean ok = productService.deleteProduct(id);
            return ok ? Result.success("删除成功", null) : Result.error("删除失败");
        } catch (RuntimeException e) {
            return Result.notFound(e.getMessage());
        }
    }

    /**
     * 查询商品详情
     * GET /products/{id}
     */
    @GetMapping("/{id}")
    public Result<Product> getById(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        if (product == null) {
            return Result.notFound("商品不存在, ID: " + id);
        }
        return Result.success(product);
    }

    /**
     * 分页查询商品列表
     * GET /products/query?name=xxx&category=xxx&status=1&page=1&pageSize=10
     */
    @GetMapping("/query")
    public Result<?> query(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {

        // 参数校验
        if (page < 1) page = 1;
        if (pageSize < 1 || pageSize > 100) pageSize = 10;

        Page<Product> result = productService.queryProducts(name, category, status, page, pageSize);

        PageResult pageResult = PageResult.of(
                (int) result.getCurrent(),
                (int) result.getSize(),
                result.getTotal()
        );

        return Result.success(result.getRecords(), pageResult);
    }
}
