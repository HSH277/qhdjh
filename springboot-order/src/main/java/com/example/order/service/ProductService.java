package com.example.order.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.order.entity.Product;

public interface ProductService extends IService<Product> {

    /** 添加商品 */
    Product addProduct(Product product);

    /** 更新商品 */
    boolean updateProduct(Product product);

    /** 删除商品 (逻辑删除) */
    boolean deleteProduct(Long id);

    /** 查询商品详情 */
    Product getProductById(Long id);

    /** 分页查询 (支持名称模糊搜索 + 分类筛选) */
    Page<Product> queryProducts(String name, String category, Integer status, int page, int pageSize);
}
