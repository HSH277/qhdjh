# 实验报告 — 电商商品 CRUD 接口开发

---

## 一、实验任务与要求

### 1.1 实验任务

基于 SpringBoot 3 + MyBatis Plus 开发电商平台商品模块的增删改查接口，实现统一返回结果、全局异常处理和完整的接口测试。

### 1.2 具体要求

1. **统一返回结果类**: 开发电商统一返回结果类，包含状态码、消息、数据、分页信息，实现全局配置
2. **商品 CRUD 接口**: 基于 RESTful 规范开发商品增删改查接口（`/products/add/delete/update/query`）
3. **全局异常处理器**: 处理参数错误、业务异常、接口不存在等问题
4. **接口测试**: 编写测试用例，完成全覆盖测试（不同参数、异常场景）

---

## 二、实验工具

| 工具 | 版本 | 用途 |
|------|------|------|
| JDK | 17 | Java 运行环境 |
| Spring Boot | 3.2.5 | Web 应用框架 |
| MyBatis Plus | 3.5.5 | ORM 持久化框架 |
| MySQL | 8.0 | 关系型数据库 |
| Maven | 3.9.15 | 项目构建工具 |
| IntelliJ IDEA / VS Code | - | 集成开发环境 |
| JUnit 5 | - | 单元测试框架 |
| MockMvc | - | 接口测试工具 |
| Postman / Apifox | - | API 接口测试工具 |

---

## 三、实验分析与设计

### 3.1 架构设计

```
请求 → Controller → Service → Mapper → MySQL
         ↓            ↓          ↓
      参数校验     业务逻辑    SQL执行
      响应封装     事务管理    结果映射
         ↓
   全局异常处理器 (GlobalExceptionHandler)
         ↓
   统一返回结果 (Result + PageResult)
```

### 3.2 统一返回结果类设计

```java
Result<T> {
    int code;           // 状态码: 200/400/404/422/500
    String message;     // 响应消息
    T data;             // 响应数据
    PageResult pageResult; // 分页信息 (仅分页查询时返回)
}

PageResult {
    int page;           // 当前页码
    int pageSize;       // 每页条数
    long total;         // 总记录数
    int totalPages;     // 总页数
}
```

### 3.3 RESTful 接口设计

| 方法 | 路径 | 说明 | HTTP 状态码 |
|------|------|------|-------------|
| POST | `/products/add` | 添加商品 | 200 |
| PUT | `/products/update` | 更新商品 | 200 |
| DELETE | `/products/delete/{id}` | 删除商品 | 200 |
| GET | `/products/{id}` | 查询商品详情 | 200 |
| GET | `/products/query` | 分页查询商品列表 | 200 |

### 3.4 异常处理设计

| 异常类型 | HTTP 状态码 | 业务码 | 说明 |
|---------|-------------|--------|------|
| IllegalArgumentException | 400 | 400 | 参数错误 |
| RuntimeException | 422 | 422 | 业务异常 |
| MethodArgumentNotValidException | 400 | 400 | 校验失败 |
| MissingServletRequestParameterException | 400 | 400 | 缺少参数 |
| HttpMessageNotReadableException | 400 | 400 | JSON 解析失败 |
| HttpRequestMethodNotSupportedException | 405 | 405 | 方法不支持 |
| NoHandlerFoundException | 404 | 404 | 接口不存在 |
| Exception | 500 | 500 | 未知异常 |

### 3.5 数据库表设计

```sql
CREATE TABLE `product` (
    `id`          BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name`        VARCHAR(200)   NOT NULL,
    `description` TEXT,
    `price`       DECIMAL(10,2)  NOT NULL,
    `stock`       INT            NOT NULL DEFAULT 0,
    `category`    VARCHAR(50),
    `image_url`   VARCHAR(500),
    `status`      TINYINT        DEFAULT 1,
    `deleted`     TINYINT        DEFAULT 0,
    `create_time` DATETIME       DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME       DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

---

## 四、实验过程

### 4.1 开发统一返回结果类

**文件**: `Result.java` + `PageResult.java`

核心方法:
```java
// 成功响应
Result.success(data)
Result.success(data, pageResult)  // 带分页

// 错误响应
Result.badRequest("参数错误")      // 400
Result.notFound("商品不存在")      // 404
Result.businessError("业务异常")   // 422
Result.error("服务器错误")         // 500
```

### 4.2 开发商品 CRUD 接口

**文件**: `ProductController.java` → `ProductService.java` → `ProductMapper.java`

**(1) 添加商品 POST /products/add**
```java
@PostMapping("/add")
public Result<Product> add(@RequestBody Product product) {
    Product saved = productService.addProduct(product);
    return Result.success("添加成功", saved);
}
```

**(2) 更新商品 PUT /products/update**
```java
@PutMapping("/update")
public Result<Void> update(@RequestBody Product product) {
    boolean ok = productService.updateProduct(product);
    return ok ? Result.success("更新成功", null) : Result.error("更新失败");
}
```

**(3) 删除商品 DELETE /products/delete/{id}**
```java
@DeleteMapping("/delete/{id}")
public Result<Void> delete(@PathVariable Long id) {
    boolean ok = productService.deleteProduct(id);
    return ok ? Result.success("删除成功", null) : Result.error("删除失败");
}
```

**(4) 查询详情 GET /products/{id}**
```java
@GetMapping("/{id}")
public Result<Product> getById(@PathVariable Long id) {
    Product product = productService.getProductById(id);
    if (product == null) return Result.notFound("商品不存在");
    return Result.success(product);
}
```

**(5) 分页查询 GET /products/query**
```java
@GetMapping("/query")
public Result<?> query(
        @RequestParam(required = false) String name,
        @RequestParam(required = false) String category,
        @RequestParam(required = false) Integer status,
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "10") int pageSize) {
    Page<Product> result = productService.queryProducts(name, category, status, page, pageSize);
    PageResult pageResult = PageResult.of(page, pageSize, result.getTotal());
    return Result.success(result.getRecords(), pageResult);
}
```

### 4.3 开发全局异常处理器

**文件**: `GlobalExceptionHandler.java`

使用 `@RestControllerAdvice` 注解，通过 `@ExceptionHandler` 捕获不同类型的异常:

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)   // 参数错误
    @ExceptionHandler(RuntimeException.class)           // 业务异常
    @ExceptionHandler(MethodArgumentNotValidException.class) // 校验失败
    @ExceptionHandler(MissingServletRequestParameterException.class) // 缺少参数
    @ExceptionHandler(HttpMessageNotReadableException.class) // JSON解析失败
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class) // 方法不支持
    @ExceptionHandler(NoHandlerFoundException.class)   // 接口不存在
    @ExceptionHandler(Exception.class)                  // 兜底处理
}
```

### 4.4 接口测试

**测试用例覆盖**: 17 个测试用例

| 编号 | 测试项 | 类型 | 预期 | 结果 |
|------|--------|------|------|------|
| TC01 | 添加商品-成功 | POST 正常 | 200 | ✅ |
| TC02 | 添加商品-无名称 | POST 异常 | 400 | ✅ |
| TC03 | 添加商品-负价格 | POST 异常 | 400 | ✅ |
| TC04 | 添加商品-负库存 | POST 异常 | 400 | ✅ |
| TC05 | 查询商品-成功 | GET 正常 | 200 | ✅ |
| TC06 | 查询商品-不存在 | GET 异常 | 404 | ✅ |
| TC07 | 分页查询-全部 | GET 正常 | 200+分页 | ✅ |
| TC08 | 分页查询-按名称 | GET 筛选 | 200 | ✅ |
| TC09 | 分页查询-按分类 | GET 筛选 | 200 | ✅ |
| TC10 | 更新商品-成功 | PUT 正常 | 200 | ✅ |
| TC11 | 更新商品-无ID | PUT 异常 | 400 | ✅ |
| TC12 | 更新商品-不存在 | PUT 异常 | 404 | ✅ |
| TC13 | 删除商品-成功 | DELETE 正常 | 200 | ✅ |
| TC14 | 删除商品-不存在 | DELETE 异常 | 404 | ✅ |
| TC15 | 查询已删除商品 | GET 异常 | 404 | ✅ |
| TC16 | 无效JSON格式 | POST 异常 | 400 | ✅ |
| TC17 | 不支持的请求方法 | METHOD 异常 | 405 | ✅ |

**测试结果**: 17/17 全部通过 ✅

---

## 五、实验总结

### 5.1 实验成果

1. **统一返回结果类**: 实现了 `Result<T>` + `PageResult` 统一封装，所有接口返回格式一致，前端解析更方便
2. **商品 CRUD 接口**: 基于 RESTful 规范实现了 5 个接口，支持增删改查和分页查询
3. **全局异常处理器**: 处理了 8 种异常类型，返回友好的错误信息和正确的 HTTP 状态码
4. **接口测试**: 17 个测试用例覆盖正常流程和异常场景，全部通过

### 5.2 技术要点

| 要点 | 说明 |
|------|------|
| MyBatis Plus BaseMapper | 继承后自动获得 CRUD 方法，无需手写 SQL |
| LambdaQueryWrapper | 类型安全的条件构建，编译期检查字段名 |
| @TableLogic | 逻辑删除注解，自动处理 `deleted` 字段 |
| @RestControllerAdvice | 全局异常处理，统一错误响应格式 |
| MockMvc | Spring Boot 测试工具，模拟 HTTP 请求 |
| PageResult | 分页信息独立封装，与业务数据分离 |

### 5.3 遇到的问题与解决

| 问题 | 解决方案 |
|------|---------|
| 中文字符 JSON 解析失败 | 确保请求头 `Content-Type: application/json; charset=utf-8` |
| 逻辑删除后查询仍返回数据 | 确认 `@TableLogic` 注解和 MyBatis Plus 配置正确 |
| 分页查询返回格式不统一 | 设计 `PageResult` 类，将分页信息从 `Result.data` 中分离 |

### 5.4 改进方向

1. 添加 Swagger/OpenAPI 文档，自动生成接口文档
2. 引入参数校验注解（`@NotBlank`, `@Min` 等），替代手动校验
3. 添加接口限流、日志记录等中间件
4. 使用 Redis 缓存热门商品数据
