-- ============================================================
-- 电商经营 AI 工具 - 数据库建表脚本
-- 数据库：ecommerce_ai
-- 字符集：utf8mb4
-- ============================================================

DROP DATABASE IF EXISTS `ecommerce_ai`;
CREATE DATABASE `ecommerce_ai` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `ecommerce_ai`;

-- -----------------------------------------------------------
-- 用户表（系统登录账号）
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username`    VARCHAR(64)  NOT NULL COMMENT '登录名',
  `password`    VARCHAR(128) NOT NULL COMMENT '密码（BCrypt）',
  `nickname`    VARCHAR(64)  DEFAULT NULL COMMENT '昵称',
  `role`        VARCHAR(32)  NOT NULL DEFAULT 'USER' COMMENT '角色：ADMIN/USER',
  `shop_id`     BIGINT       DEFAULT NULL COMMENT '所属店铺',
  `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户';

-- -----------------------------------------------------------
-- 店铺表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `shop`;
CREATE TABLE `shop` (
  `id`             BIGINT       NOT NULL AUTO_INCREMENT,
  `name`           VARCHAR(128) NOT NULL COMMENT '店铺名称',
  `category`       VARCHAR(64)  DEFAULT NULL COMMENT '主营类目',
  `description`    VARCHAR(512) DEFAULT NULL COMMENT '店铺简介',
  `established_at` DATE         DEFAULT NULL COMMENT '开店日期',
  `create_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='店铺';

-- -----------------------------------------------------------
-- 商品表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `product`;
CREATE TABLE `product` (
  `id`          BIGINT        NOT NULL AUTO_INCREMENT,
  `shop_id`     BIGINT        NOT NULL COMMENT '所属店铺',
  `name`        VARCHAR(128)  NOT NULL COMMENT '商品名称',
  `category`    VARCHAR(64)   DEFAULT NULL COMMENT '类目',
  `price`       DECIMAL(10,2) NOT NULL COMMENT '单价',
  `stock`       INT           NOT NULL DEFAULT 0 COMMENT '库存',
  `description` VARCHAR(512)  DEFAULT NULL COMMENT '描述',
  `create_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_shop` (`shop_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品';

-- -----------------------------------------------------------
-- 订单表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders` (
  `id`             BIGINT        NOT NULL AUTO_INCREMENT,
  `order_no`       VARCHAR(32)   NOT NULL COMMENT '订单号',
  `shop_id`        BIGINT        NOT NULL,
  `product_id`     BIGINT        NOT NULL,
  `quantity`       INT           NOT NULL DEFAULT 1,
  `amount`         DECIMAL(12,2) NOT NULL COMMENT '订单金额',
  `source`         VARCHAR(32)   DEFAULT NULL COMMENT '流量来源：SEARCH/RECOMMEND/AD/DIRECT/SOCIAL',
  `status`         VARCHAR(32)   NOT NULL DEFAULT 'PAID' COMMENT 'PAID/SHIPPED/DONE/REFUNDED',
  `create_time`    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_shop_time` (`shop_id`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单';

-- -----------------------------------------------------------
-- 评价表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `review`;
CREATE TABLE `review` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT,
  `shop_id`     BIGINT       NOT NULL,
  `product_id`  BIGINT       NOT NULL,
  `user_name`   VARCHAR(64)  DEFAULT NULL COMMENT '评价用户',
  `rating`      TINYINT      NOT NULL COMMENT '1-5 星',
  `content`     VARCHAR(1024) NOT NULL COMMENT '评价内容',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_shop` (`shop_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价';

-- -----------------------------------------------------------
-- 流量记录表（按天聚合）
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `traffic_daily`;
CREATE TABLE `traffic_daily` (
  `id`          BIGINT NOT NULL AUTO_INCREMENT,
  `shop_id`     BIGINT NOT NULL,
  `stat_date`   DATE   NOT NULL COMMENT '统计日期',
  `pv`          INT    NOT NULL DEFAULT 0 COMMENT '页面浏览',
  `uv`          INT    NOT NULL DEFAULT 0 COMMENT '独立访客',
  `orders`      INT    NOT NULL DEFAULT 0 COMMENT '当日下单数',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_shop_date` (`shop_id`, `stat_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='每日流量';

-- -----------------------------------------------------------
-- 知识库文档表（RAG 语料）
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `knowledge_doc`;
CREATE TABLE `knowledge_doc` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT,
  `shop_id`     BIGINT       DEFAULT NULL COMMENT '所属店铺，NULL=通用',
  `title`       VARCHAR(256) NOT NULL COMMENT '标题',
  `content`     MEDIUMTEXT   NOT NULL COMMENT '正文',
  `source`      VARCHAR(64)  DEFAULT NULL COMMENT '来源',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_shop` (`shop_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识库文档';

-- -----------------------------------------------------------
-- 对话历史表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `chat_history`;
CREATE TABLE `chat_history` (
  `id`          BIGINT   NOT NULL AUTO_INCREMENT,
  `user_id`     BIGINT   NOT NULL,
  `shop_id`     BIGINT   DEFAULT NULL,
  `role`        VARCHAR(16) NOT NULL COMMENT 'user/assistant',
  `content`     TEXT     NOT NULL,
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对话历史';
