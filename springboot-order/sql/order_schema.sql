-- =============================================
-- 电商订单模块表结构
-- =============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS ecommerce DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ecommerce;

-- 1. 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id`         BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    `username`   VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名',
    `password`   VARCHAR(255) NOT NULL COMMENT '密码(加密)',
    `email`      VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `phone`      VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    `status`     TINYINT      DEFAULT 1 COMMENT '状态: 1-正常 0-禁用',
    `deleted`    TINYINT      DEFAULT 0 COMMENT '逻辑删除: 0-未删 1-已删',
    `create_time` DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 商品表

CREATE TABLE IF NOT EXISTS `product` (
    `id`          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '商品ID',
    `name`        VARCHAR(200)   NOT NULL COMMENT '商品名称',
    `description` TEXT           DEFAULT NULL COMMENT '商品描述',
    `price`       DECIMAL(10,2)  NOT NULL COMMENT '商品价格',
    `stock`       INT            NOT NULL DEFAULT 0 COMMENT '库存数量',
    `category`    VARCHAR(50)    DEFAULT NULL COMMENT '分类',
    `image_url`   VARCHAR(500)   DEFAULT NULL COMMENT '图片URL',
    `status`      TINYINT        DEFAULT 1 COMMENT '状态: 1-上架 0-下架',
    `deleted`     TINYINT        DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME       DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME       DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 3. 订单主表 (核心表)
CREATE TABLE IF NOT EXISTS `orders` (
    `id`           BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '订单ID',
    `order_no`     VARCHAR(64)    NOT NULL UNIQUE COMMENT '订单编号',
    `user_id`      BIGINT         NOT NULL COMMENT '用户ID',
    `total_amount` DECIMAL(12,2)  NOT NULL COMMENT '订单总金额',
    `status`       VARCHAR(20)    NOT NULL DEFAULT 'PENDING' COMMENT '订单状态: PENDING-待付款 PAID-已付款 SHIPPED-已发货 COMPLETED-已完成 CANCELLED-已取消',
    `remark`       VARCHAR(500)   DEFAULT NULL COMMENT '订单备注',
    `address`      VARCHAR(500)   DEFAULT NULL COMMENT '收货地址',
    `phone`        VARCHAR(20)    DEFAULT NULL COMMENT '联系电话',
    `pay_time`     DATETIME       DEFAULT NULL COMMENT '支付时间',
    `ship_time`    DATETIME       DEFAULT NULL COMMENT '发货时间',
    `complete_time` DATETIME      DEFAULT NULL COMMENT '完成时间',
    `deleted`      TINYINT        DEFAULT 0 COMMENT '逻辑删除',
    `create_time`  DATETIME       DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`  DATETIME       DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_order_no` (`order_no`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单主表';

-- 4. 订单明细表
CREATE TABLE IF NOT EXISTS `order_item` (
    `id`          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '明细ID',
    `order_id`    BIGINT         NOT NULL COMMENT '订单ID',
    `product_id`  BIGINT         NOT NULL COMMENT '商品ID',
    `product_name` VARCHAR(200)  NOT NULL COMMENT '商品名称(冗余)',
    `product_price` DECIMAL(10,2) NOT NULL COMMENT '商品单价(下单时快照)',
    `quantity`    INT            NOT NULL COMMENT '购买数量',
    `subtotal`    DECIMAL(12,2)  NOT NULL COMMENT '小计金额',
    `deleted`     TINYINT        DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME       DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

-- =============================================
-- 示例数据
-- =============================================

-- 用户
INSERT INTO `user` (`username`, `password`, `email`, `phone`) VALUES
('zhangsan', '$2a$10$xxxx', 'zhangsan@example.com', '13800001111'),
('lisi',     '$2a$10$xxxx', 'lisi@example.com',     '13800002222');

-- 商品
INSERT INTO `product` (`name`, `description`, `price`, `stock`, `category`) VALUES
('无线蓝牙耳机',   '高品质降噪蓝牙耳机',     299.00, 50,  '电子产品'),
('机械键盘 RGB',   '青轴机械键盘',           459.00, 30,  '电子产品'),
('纯棉T恤 男款',   '100%纯棉面料',           89.00,  100, '服装'),
('JavaScript高级程序设计', '前端开发经典',    79.00,  8,   '图书'),
('便携式充电宝',    '20000mAh大容量',        129.00, 45,  '电子产品');
