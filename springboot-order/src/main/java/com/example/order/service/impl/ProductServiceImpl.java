package com.example.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.order.entity.Product;
import com.example.order.mapper.ProductMapper;
import com.example.order.service.ProductService;
import org.springframework.stereotype.Service;

@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    @Override
    public Product addProduct(Product product) {
        // 参数校验
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("商品名称不能为空");
        }
        if (product.getPrice() == null || product.getPrice().signum() <= 0) {
            throw new IllegalArgumentException("商品价格必须大于0");
        }
        if (product.getStock() == null || product.getStock() < 0) {
            throw new IllegalArgumentException("库存不能为负数");
        }

        // 设置默认值
        if (product.getStatus() == null) {
            product.setStatus(1); // 默认上架
        }
        if (product.getDeleted() == null) {
            product.setDeleted(0);
        }

        save(product);
        return product;
    }

    @Override
    public boolean updateProduct(Product product) {
        if (product.getId() == null) {
            throw new IllegalArgumentException("商品ID不能为空");
        }

        // 检查商品是否存在
        Product existing = getById(product.getId());
        if (existing == null) {
            throw new RuntimeException("商品不存在, ID: " + product.getId());
        }

        // 校验价格
        if (product.getPrice() != null && product.getPrice().signum() <= 0) {
            throw new IllegalArgumentException("商品价格必须大于0");
        }

        return updateById(product);
    }

    @Override
    public boolean deleteProduct(Long id) {
        Product existing = getById(id);
        if (existing == null) {
            throw new RuntimeException("商品不存在, ID: " + id);
        }
        return removeById(id); // 逻辑删除
    }

    @Override
    public Product getProductById(Long id) {
        return getById(id);
    }

    @Override
    public Page<Product> queryProducts(String name, String category, Integer status, int page, int pageSize) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();

        // 名称模糊搜索
        if (name != null && !name.trim().isEmpty()) {
            wrapper.like(Product::getName, name.trim());
        }

        // 分类精确筛选
        if (category != null && !category.trim().isEmpty()) {
            wrapper.eq(Product::getCategory, category.trim());
        }

        // 状态筛选
        if (status != null) {
            wrapper.eq(Product::getStatus, status);
        }

        wrapper.orderByDesc(Product::getCreateTime);
        return page(new Page<>(page, pageSize), wrapper);
    }
}
