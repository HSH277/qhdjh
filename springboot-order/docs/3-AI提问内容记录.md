# AI 提问内容记录

## 第一轮：技术选型确认

**提问:**
> 基于 SpringBoot3+MyBatis Plus 实现电商数据库订单模块的 CRUD 接口，完成接口测试

**AI 回复摘要:**
- 确认 Java 版本兼容性 (SpringBoot3 需要 Java 17+)
- 推荐 Eclipse Temurin JDK 17
- 设计项目结构: Controller → Service → Mapper → Entity
- 规划 7 个 CRUD 接口

---

## 第二轮：环境配置

**提问:**
> 你本地安装的 Java 版本是？使用哪种构建工具？

**AI 回复摘要:**
- 检测到 Java 8，提示 SpringBoot 3 不兼容
- 通过 winget 安装 JDK 17 (Eclipse Temurin)
- 使用 Maven 作为构建工具

---

## 第三轮：代码生成

**AI 执行内容:**
1. 创建 `pom.xml` — SpringBoot 3.2.5 + MyBatis Plus 3.5.5 依赖
2. 创建 `application.yml` — 数据库连接、MyBatis Plus 配置
3. 创建 `order_schema.sql` — 4 张表 (user, product, orders, order_item)
4. 创建实体类 `Order.java`, `OrderItem.java` — MyBatis Plus 注解
5. 创建 `MybatisPlusConfig.java` — 分页插件 + 自动填充
6. 创建 Mapper 接口 — 继承 BaseMapper
7. 创建 `OrderService` + `OrderServiceImpl` — 业务逻辑 + 事务
8. 创建 `OrderController` — 7 个 REST 接口
9. 创建 `Result.java` — 统一响应封装
10. 创建 `GlobalExceptionHandler.java` — 全局异常处理
11. 创建 `OrderControllerTest.java` — 8 个测试用例

---

## AI 工具使用总结

| 场景 | 说明 |
|------|------|
| 技术选型 | 确认版本兼容性，推荐 JDK 安装方式 |
| 架构设计 | 设计分层结构，规划接口 |
| 代码生成 | 一次性生成完整项目代码 |
| 测试编写 | 自动生成测试用例覆盖所有接口 |
