# 分布式营销交易中台 - MySQL 数据库脚本

## 用户库 (user_db_0, user_db_1)
CREATE DATABASE IF NOT EXISTS user_db_0 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS user_db_1 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE user_db_0;

-- 用户表（分表）
CREATE TABLE `user_info_0` (
  `id` BIGINT NOT NULL COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码',
  `nickname` VARCHAR(50) COMMENT '昵称',
  `phone` VARCHAR(20) COMMENT '手机号',
  `email` VARCHAR(100) COMMENT '邮箱',
  `avatar` VARCHAR(255) COMMENT '头像',
  `status` TINYINT DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT,
  `update_by` BIGINT,
  `deleted` TINYINT DEFAULT 0,
  `version` INT DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户信息表';

CREATE TABLE `user_info_1` LIKE `user_info_0`;

## 商品库 (product_db)
CREATE DATABASE IF NOT EXISTS product_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE product_db;

-- 商品表
CREATE TABLE `product_info` (
  `id` BIGINT NOT NULL COMMENT '商品ID',
  `product_name` VARCHAR(200) NOT NULL COMMENT '商品名称',
  `product_desc` TEXT COMMENT '商品描述',
  `category_id` BIGINT COMMENT '分类ID',
  `brand_id` BIGINT COMMENT '品牌ID',
  `price` DECIMAL(10,2) NOT NULL COMMENT '价格',
  `stock` INT NOT NULL DEFAULT 0 COMMENT '库存',
  `sold_count` INT DEFAULT 0 COMMENT '销量',
  `main_image` VARCHAR(255) COMMENT '主图',
  `images` TEXT COMMENT '商品图片（JSON）',
  `status` TINYINT DEFAULT 1 COMMENT '状态：1-上架，0-下架',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT,
  `update_by` BIGINT,
  `deleted` TINYINT DEFAULT 0,
  `version` INT DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_category` (`category_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品信息表';

-- 库存表（独立表，支持高并发扣减）
CREATE TABLE `product_stock` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `available_stock` INT NOT NULL DEFAULT 0 COMMENT '可用库存',
  `locked_stock` INT NOT NULL DEFAULT 0 COMMENT '锁定库存',
  `version` INT DEFAULT 0 COMMENT '乐观锁版本号',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品库存表';

## 订单库 (order_db_0, order_db_1)
CREATE DATABASE IF NOT EXISTS order_db_0 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS order_db_1 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE order_db_0;

-- 订单表（分表）
CREATE TABLE `order_info_0` (
  `id` BIGINT NOT NULL COMMENT '订单ID',
  `order_no` VARCHAR(50) NOT NULL COMMENT '订单号',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `product_name` VARCHAR(200) COMMENT '商品名称',
  `quantity` INT NOT NULL COMMENT '数量',
  `price` DECIMAL(10,2) NOT NULL COMMENT '单价',
  `total_amount` DECIMAL(10,2) NOT NULL COMMENT '总金额',
  `discount_amount` DECIMAL(10,2) DEFAULT 0 COMMENT '优惠金额',
  `actual_amount` DECIMAL(10,2) NOT NULL COMMENT '实付金额',
  `status` TINYINT NOT NULL COMMENT '订单状态：1-待支付，2-已支付，3-已取消，4-已完成',
  `order_type` TINYINT COMMENT '订单类型：1-普通，2-拼团，3-秒杀',
  `group_no` VARCHAR(50) COMMENT '拼团编号',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `pay_time` DATETIME COMMENT '支付时间',
  `cancel_time` DATETIME COMMENT '取消时间',
  `create_by` BIGINT,
  `update_by` BIGINT,
  `deleted` TINYINT DEFAULT 0,
  `version` INT DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单信息表';

CREATE TABLE `order_info_1` LIKE `order_info_0`;

## 营销库 (marketing_db)
CREATE DATABASE IF NOT EXISTS marketing_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE marketing_db;

-- 拼团活动表
CREATE TABLE `group_buy_activity` (
  `id` BIGINT NOT NULL COMMENT '活动ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `activity_name` VARCHAR(200) NOT NULL COMMENT '活动名称',
  `activity_desc` TEXT COMMENT '活动描述',
  `original_price` DECIMAL(10,2) NOT NULL COMMENT '原价',
  `group_price` DECIMAL(10,2) NOT NULL COMMENT '拼团价',
  `group_size` INT NOT NULL COMMENT '成团人数',
  `stock` INT NOT NULL COMMENT '活动库存',
  `sold_count` INT DEFAULT 0 COMMENT '已售数量',
  `start_time` DATETIME NOT NULL COMMENT '开始时间',
  `end_time` DATETIME NOT NULL COMMENT '结束时间',
  `limit_per_user` INT DEFAULT 1 COMMENT '每人限购',
  `status` TINYINT DEFAULT 1 COMMENT '状态：1-进行中，0-已结束',
  `timeout_hours` INT DEFAULT 24 COMMENT '拼团超时时间（小时）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT,
  `update_by` BIGINT,
  `deleted` TINYINT DEFAULT 0,
  `version` INT DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_product` (`product_id`),
  KEY `idx_time` (`start_time`, `end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拼团活动表';

-- 拼团记录表
CREATE TABLE `group_buy_record` (
  `id` BIGINT NOT NULL COMMENT '记录ID',
  `activity_id` BIGINT NOT NULL COMMENT '活动ID',
  `group_no` VARCHAR(50) NOT NULL COMMENT '拼团编号',
  `leader_id` BIGINT NOT NULL COMMENT '团长ID',
  `group_size` INT NOT NULL COMMENT '成团人数',
  `current_count` INT DEFAULT 0 COMMENT '当前人数',
  `status` TINYINT DEFAULT 1 COMMENT '状态：1-进行中，2-成功，3-失败',
  `start_time` DATETIME COMMENT '开始时间',
  `expire_time` DATETIME COMMENT '过期时间',
  `complete_time` DATETIME COMMENT '完成时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT,
  `update_by` BIGINT,
  `deleted` TINYINT DEFAULT 0,
  `version` INT DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_group_no` (`group_no`),
  KEY `idx_activity` (`activity_id`),
  KEY `idx_leader` (`leader_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拼团记录表';

-- 拼团用户表
CREATE TABLE `group_buy_user` (
  `id` BIGINT NOT NULL COMMENT 'ID',
  `activity_id` BIGINT NOT NULL COMMENT '活动ID',
  `group_no` VARCHAR(50) NOT NULL COMMENT '拼团编号',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `order_id` BIGINT COMMENT '订单ID',
  `is_leader` TINYINT DEFAULT 0 COMMENT '是否团长：1-是，0-否',
  `status` TINYINT DEFAULT 1 COMMENT '状态：1-待成团，2-成功，3-失败',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT,
  `update_by` BIGINT,
  `deleted` TINYINT DEFAULT 0,
  `version` INT DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_group_no` (`group_no`),
  KEY `idx_user` (`user_id`),
  KEY `idx_activity` (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拼团用户表';

-- 秒杀活动表
CREATE TABLE `seckill_activity` (
  `id` BIGINT NOT NULL COMMENT '活动ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `activity_name` VARCHAR(200) NOT NULL COMMENT '活动名称',
  `seckill_price` DECIMAL(10,2) NOT NULL COMMENT '秒杀价',
  `stock` INT NOT NULL COMMENT '秒杀库存',
  `start_time` DATETIME NOT NULL COMMENT '开始时间',
  `end_time` DATETIME NOT NULL COMMENT '结束时间',
  `limit_per_user` INT DEFAULT 1 COMMENT '每人限购',
  `status` TINYINT DEFAULT 1 COMMENT '状态',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT,
  `update_by` BIGINT,
  `deleted` TINYINT DEFAULT 0,
  `version` INT DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀活动表';

## 支付库 (payment_db)
CREATE DATABASE IF NOT EXISTS payment_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE payment_db;

-- 支付记录表
CREATE TABLE `payment_record` (
  `id` BIGINT NOT NULL COMMENT '支付ID',
  `payment_no` VARCHAR(50) NOT NULL COMMENT '支付单号',
  `order_no` VARCHAR(50) NOT NULL COMMENT '订单号',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `amount` DECIMAL(10,2) NOT NULL COMMENT '支付金额',
  `payment_type` TINYINT COMMENT '支付方式：1-支付宝，2-微信',
  `status` TINYINT DEFAULT 1 COMMENT '状态：1-待支付，2-已支付，3-已退款',
  `third_party_no` VARCHAR(100) COMMENT '第三方支付单号',
  `pay_time` DATETIME COMMENT '支付时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_by` BIGINT,
  `update_by` BIGINT,
  `deleted` TINYINT DEFAULT 0,
  `version` INT DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_payment_no` (`payment_no`),
  KEY `idx_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付记录表';

