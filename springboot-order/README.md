# 电商平台 - SpringBoot3 + MyBatis Plus

电商平台商品模块 + 订单模块 CRUD 接口实现。

## 技术栈

- Java 17 + Spring Boot 3.2.5
- MyBatis Plus 3.5.5
- MySQL
- Maven

## 项目结构

```
src/main/java/com/example/order/
├── OrderApplication.java              # 启动类
├── common/
│   ├── Result.java                    # 统一返回结果类
│   ├── PageResult.java                # 分页信息类
│   └── GlobalExceptionHandler.java    # 全局异常处理器
├── config/
│   └── MybatisPlusConfig.java         # 分页插件 + 自动填充
├── entity/
│   ├── Product.java                   # 商品实体
│   ├── Order.java                     # 订单主表实体
│   └── OrderItem.java                 # 订单明细实体
├── mapper/
│   ├── ProductMapper.java             # 商品 Mapper
│   ├── OrderMapper.java               # 订单 Mapper
│   └── OrderItemMapper.java           # 明细 Mapper
├── service/
│   ├── ProductService.java            # 商品服务接口
│   ├── OrderService.java              # 订单服务接口
│   └── impl/
│       ├── ProductServiceImpl.java    # 商品服务实现
│       └── OrderServiceImpl.java      # 订单服务实现
└── controller/
    ├── ProductController.java         # 商品 CRUD 接口
    └── OrderController.java           # 订单 CRUD 接口
```

## 快速开始

### 1. 初始化数据库

```bash
mysql -u root -p < sql/order_schema.sql
```

### 2. 修改配置

编辑 `src/main/resources/application.yml` 中的数据库连接信息。

### 3. 运行

```bash
mvn spring-boot:run
```

### 4. 测试

```bash
mvn test
```

## API 接口

### 商品模块 /products

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /products/add | 添加商品 |
| PUT | /products/update | 更新商品 |
| DELETE | /products/delete/{id} | 删除商品 (逻辑删除) |
| GET | /products/{id} | 查询商品详情 |
| GET | /products/query?name=&category=&page=1&pageSize=10 | 分页查询 |

### 订单模块 /api/orders

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/orders | 创建订单 |
| GET | /api/orders | 分页查询 |
| GET | /api/orders/{id} | 按 ID 查询 |
| GET | /api/orders/detail?orderNo=xxx | 按订单号查询 |
| PUT | /api/orders/{id}/status?status=xxx | 更新状态 |
| PUT | /api/orders/{id}/cancel | 取消订单 |
| DELETE | /api/orders/{id} | 删除订单 |

### 统一返回格式

```json
{
    "code": 200,
    "message": "操作成功",
    "data": { ... },
    "pageResult": {
        "page": 1,
        "pageSize": 10,
        "total": 100,
        "totalPages": 10
    }
}
```
