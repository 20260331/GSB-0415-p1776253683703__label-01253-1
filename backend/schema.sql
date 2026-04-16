-- 稳驾到汽车租赁服务系统 - 数据库初始化脚本

-- 创建数据库
CREATE DATABASE IF NOT EXISTS car_rental DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE car_rental;

-- 1. 用户表
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码（BCrypt加密）',
  `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `id_card` VARCHAR(18) DEFAULT NULL COMMENT '身份证号',
  `driver_license` VARCHAR(50) DEFAULT NULL COMMENT '驾驶证号',
  `role` TINYINT NOT NULL DEFAULT 1 COMMENT '角色：0-管理员，1-普通用户',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_phone` (`phone`),
  KEY `idx_role` (`role`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 2. 车辆分类表
DROP TABLE IF EXISTS `vehicle_category`;
CREATE TABLE `vehicle_category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='车辆分类表';

-- 3. 车辆表
DROP TABLE IF EXISTS `vehicle`;
CREATE TABLE `vehicle` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '车辆ID',
  `plate_number` VARCHAR(20) NOT NULL COMMENT '车牌号',
  `brand` VARCHAR(50) NOT NULL COMMENT '品牌',
  `model` VARCHAR(50) NOT NULL COMMENT '型号',
  `category_id` BIGINT NOT NULL COMMENT '分类ID',
  `daily_rent` DECIMAL(10,2) NOT NULL COMMENT '日租金（元）',
  `color` VARCHAR(20) DEFAULT NULL COMMENT '颜色',
  `seats` INT NOT NULL DEFAULT 5 COMMENT '座位数',
  `image_url` VARCHAR(500) DEFAULT NULL COMMENT '车辆图片URL',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-维护中，1-可租赁，2-已租出',
  `description` TEXT COMMENT '车辆描述',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_plate_number` (`plate_number`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_status` (`status`),
  KEY `idx_daily_rent` (`daily_rent`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='车辆表';

-- 4. 租赁订单表
DROP TABLE IF EXISTS `rental_order`;
CREATE TABLE `rental_order` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` VARCHAR(32) NOT NULL COMMENT '订单号',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `vehicle_id` BIGINT NOT NULL COMMENT '车辆ID',
  `start_time` DATETIME NOT NULL COMMENT '租赁开始时间',
  `end_time` DATETIME NOT NULL COMMENT '租赁结束时间',
  `rental_days` INT NOT NULL COMMENT '租赁天数',
  `total_amount` DECIMAL(10,2) NOT NULL COMMENT '总金额（元）',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-待支付，1-已支付，2-租赁中，3-已归还，4-已取消',
  `remark` TEXT COMMENT '备注',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_vehicle_id` (`vehicle_id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='租赁订单表';

-- 5. 支付记录表
DROP TABLE IF EXISTS `payment`;
CREATE TABLE `payment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '支付ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `payment_no` VARCHAR(64) NOT NULL COMMENT '支付流水号',
  `amount` DECIMAL(10,2) NOT NULL COMMENT '支付金额',
  `payment_method` TINYINT NOT NULL DEFAULT 1 COMMENT '支付方式：1-微信，2-支付宝，3-现金',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-待支付，1-已支付，2-已退款',
  `payment_time` DATETIME DEFAULT NULL COMMENT '支付时间',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_payment_no` (`payment_no`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='支付记录表';

-- 6. 操作日志表
DROP TABLE IF EXISTS `operation_log`;
CREATE TABLE `operation_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id` BIGINT DEFAULT NULL COMMENT '操作用户ID',
  `module` VARCHAR(50) DEFAULT NULL COMMENT '模块名称',
  `operation` VARCHAR(100) DEFAULT NULL COMMENT '操作描述',
  `method` VARCHAR(200) DEFAULT NULL COMMENT '方法名',
  `params` TEXT COMMENT '请求参数',
  `ip` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- 7. 评价表
DROP TABLE IF EXISTS `review`;
CREATE TABLE `review` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评价ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `vehicle_id` BIGINT NOT NULL COMMENT '车辆ID',
  `rating` TINYINT NOT NULL COMMENT '评分（1-5星）',
  `content` TEXT COMMENT '评价内容',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_id` (`order_id`),
  KEY `idx_vehicle_id` (`vehicle_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评价表';

-- ================================
-- 初始化数据
-- ================================

-- 插入管理员账号（密码：admin123）
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `phone`, `role`, `status`) 
VALUES ('admin', '$2a$10$1rHVh1D0ZYsdMHNY/6y6qutoZYfSZUjSaOnmcsASPVntfQGEHdBFS', '系统管理员', '13800138000', 0, 1);

-- 插入测试用户（密码：user123）
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `phone`, `id_card`, `driver_license`, `role`, `status`) VALUES
('testuser', '$2a$10$1rHVh1D0ZYsdMHNY/6y6qutoZYfSZUjSaOnmcsASPVntfQGEHdBFS', '张三', '13900139000', '110101199001011234', 'D110101199001011234', 1, 1),
('zhangwei', '$2a$10$1rHVh1D0ZYsdMHNY/6y6qutoZYfSZUjSaOnmcsASPVntfQGEHdBFS', '张伟', '13800138001', '110101199101021234', 'D110101199101021234', 1, 1),
('lina', '$2a$10$1rHVh1D0ZYsdMHNY/6y6qutoZYfSZUjSaOnmcsASPVntfQGEHdBFS', '李娜', '13800138002', '110101199202031234', 'D110101199202031234', 1, 1),
('wangfang', '$2a$10$1rHVh1D0ZYsdMHNY/6y6qutoZYfSZUjSaOnmcsASPVntfQGEHdBFS', '王芳', '13800138003', '110101199303041234', 'D110101199303041234', 1, 1),
('liuqiang', '$2a$10$1rHVh1D0ZYsdMHNY/6y6qutoZYfSZUjSaOnmcsASPVntfQGEHdBFS', '刘强', '13800138004', '110101199404051234', 'D110101199404051234', 1, 1),
('chenmin', '$2a$10$1rHVh1D0ZYsdMHNY/6y6qutoZYfSZUjSaOnmcsASPVntfQGEHdBFS', '陈敏', '13800138005', '110101199505061234', 'D110101199505061234', 1, 1);

-- 插入车辆分类
INSERT INTO `vehicle_category` (`name`, `sort_order`) VALUES
('经济型', 1),
('舒适型', 2),
('商务型', 3),
('豪华型', 4),
('SUV', 5);

-- 插入测试车辆 (丰富的车辆数据，使用本地图片)
-- 图片存放在: backend/uploads/vehicles/
INSERT INTO `vehicle` (`plate_number`, `brand`, `model`, `category_id`, `daily_rent`, `color`, `seats`, `image_url`, `status`, `description`) VALUES
-- 经济型车辆
('京A88888', '大众', '朗逸', 1, 150.00, '白色', 5, 'vehicles/lavida.jpg', 1, '经济实惠，油耗低，适合日常出行和短途旅行，1.5L自然吸气发动机'),
('京A12345', '丰田', '卡罗拉', 1, 160.00, '银色', 5, 'vehicles/corolla.jpg', 1, '全球销量冠军，省油可靠，维修保养方便，CVT变速箱平顺舒适'),
('京A23456', '日产', '轩逸', 1, 155.00, '珍珠白', 5, 'vehicles/sylphy.jpg', 1, '移动沙发美誉，乘坐舒适性极佳，适合家庭出游'),
('京A34567', '本田', '思域', 1, 180.00, '炫动蓝', 5, 'vehicles/civic.jpg', 1, '运动型家轿，操控出色，外观时尚，深受年轻人喜爱'),

-- 舒适型车辆
('京B99999', '丰田', '凯美瑞', 2, 280.00, '黑色', 5, 'vehicles/camry.jpg', 1, '中型轿车标杆，舒适空间大，商务出行首选，2.0L动力充沛'),
('京E55555', '本田', '雅阁', 2, 250.00, '钛晶灰', 5, 'vehicles/accord.jpg', 1, '省油耐用，性价比高，混动版本油耗低至4L/100km'),
('京B12345', '大众', '迈腾', 2, 290.00, '极地白', 5, 'vehicles/passat.jpg', 1, '德系品质，底盘扎实，高速稳定性优秀，商务接待首选'),
('京B23456', '别克', 'GL8', 2, 450.00, '象牙白', 7, 'vehicles/gl8.jpg', 1, '商务MPV领导者，7座布局宽敞舒适，第二排航空座椅'),

-- 商务型车辆
('京C66666', '奥迪', 'A6L', 3, 500.00, '银色', 5, 'vehicles/a6l.jpg', 1, '商务豪华轿车，彰显品味，MMI系统智能便捷，Quattro四驱系统'),
('京C12345', '奔驰', 'C级', 3, 480.00, '曜岩黑', 5, 'vehicles/benz-c.jpg', 1, '豪华品牌入门之选，内饰精致，驾驶质感一流'),
('京C23456', '宝马', '3系', 3, 520.00, '矿石白', 5, 'vehicles/bmw-3.jpg', 1, '运动豪华轿车，操控王者，2.0T动力强劲，后驱乐趣无穷'),
('京C34567', '沃尔沃', 'S90', 3, 550.00, '水晶白', 5, 'vehicles/s90.jpg', 1, '北欧豪华轿车，安全配置顶级，内饰简约大气'),

-- 豪华型车辆
('京D11111', '奔驰', 'E级', 4, 800.00, '曜岩黑', 5, 'vehicles/benz-e.jpg', 1, '中大型豪华轿车，顶级舒适体验，L2级自动驾驶，柏林之声音响'),
('京D22222', '宝马', '5系', 4, 750.00, '碳黑', 5, 'vehicles/bmw-5.jpg', 1, '豪华商务轿车，动力强劲，科技配置丰富，驾驶乐趣十足'),
('京D33333', '奔驰', 'S级', 4, 1800.00, '玛瑙黑', 5, 'vehicles/benz-s.jpg', 1, '豪华轿车旗舰，科技配置顶级，后排行政座椅带按摩功能'),
('京D44444', '宝马', '7系', 4, 1600.00, '炭黑', 5, 'vehicles/bmw-7.jpg', 1, '宝马旗舰轿车，动力强劲，水晶档把，后排娱乐系统'),
('京D55555', '保时捷', 'Panamera', 4, 2500.00, '玛瑙红', 4, 'vehicles/panamera.jpg', 1, '豪华运动轿跑，V8双涡轮增压，运动排气声浪，极致驾驶体验'),
('京D66666', '特斯拉', 'Model S', 4, 1200.00, '珍珠白', 5, 'vehicles/tesla-s.jpg', 1, '电动性能轿车，百公里加速3.2秒，续航715公里'),

-- SUV车型
('京E77777', '宝马', 'X5', 5, 900.00, '宝石青', 5, 'vehicles/bmw-x5.jpg', 1, '中大型豪华SUV，动力强劲，Xdrive四驱系统，适合长途旅行'),
('京E12345', '奥迪', 'Q5L', 5, 650.00, '冰川白', 5, 'vehicles/q5l.jpg', 1, '豪华中型SUV，空间宽敞，Quattro四驱，城市越野两相宜'),
('京E23456', '奔驰', 'GLC', 5, 680.00, '极地银', 5, 'vehicles/glc.jpg', 1, '奔驰SUV热销车型，豪华舒适，4MATIC四驱，通过性好'),
('京E34567', '丰田', '汉兰达', 5, 550.00, '珍珠白', 7, 'vehicles/highlander.jpg', 1, '7座中型SUV，家用首选，空间大，保值率高，可靠耐用'),
('京E45678', '本田', 'CR-V', 5, 380.00, '冰河银', 5, 'vehicles/crv.jpg', 1, '紧凑型SUV标杆，油耗低，空间利用率高，城市代步理想'),
('京E56789', '特斯拉', 'Model Y', 5, 700.00, '冷光银', 5, 'vehicles/tesla-y.jpg', 1, '电动SUV新星，自动驾驶，续航594公里，科技感十足'),
('京E67890', '保时捷', 'Cayenne', 5, 2000.00, '火山灰', 5, 'vehicles/cayenne.jpg', 1, '豪华运动SUV，V6发动机，运动排气，操控如轿跑般灵活'),
('京E78901', '路虎', '揽胜', 5, 1800.00, '圣托里尼黑', 5, 'vehicles/rangerover.jpg', 1, '全地形豪华SUV，越野能力强，内饰奢华，彰显尊贵身份');

-- 插入测试订单
-- 车辆ID对照: 1-朗逸(150), 2-卡罗拉(160), 3-轩逸(155), 4-思域(180), 5-凯美瑞(280), 6-雅阁(250), 7-迈腾(290), 8-GL8(450)
-- 9-A6L(500), 10-奔驰C(480), 11-宝马3(520), 12-S90(550), 13-奔驰E(800), 14-宝马5(750), 15-奔驰S(1800), 16-宝马7(1600)
-- 17-Panamera(2500), 18-Model S(1200), 19-X5(900), 20-Q5L(650), 21-GLC(680), 22-汉兰达(550), 23-CR-V(380), 24-Model Y(700)
-- 25-Cayenne(2000), 26-揽胜(1800)
INSERT INTO `rental_order` (`order_no`, `user_id`, `vehicle_id`, `start_time`, `end_time`, `rental_days`, `total_amount`, `status`, `remark`) VALUES
-- 已完成订单
('RO20260115000001', 2, 1, '2026-01-15 10:00:00', '2026-01-17 10:00:00', 2, 300.00, 3, '车况良好，准时归还'),
('RO20260118000001', 3, 5, '2026-01-18 14:00:00', '2026-01-23 14:00:00', 5, 1400.00, 3, '商务出差使用'),
('RO20260120000001', 4, 8, '2026-01-20 09:00:00', '2026-01-22 09:00:00', 2, 900.00, 3, '周末自驾游'),
('RO20260122000001', 5, 3, '2026-01-22 15:00:00', '2026-01-25 15:00:00', 3, 465.00, 3, '接待客户使用'),

-- 租赁中订单
('RO20260128000001', 6, 11, '2026-01-28 10:00:00', '2026-02-02 10:00:00', 5, 2600.00, 2, '春节返乡用车'),
('RO20260129000001', 7, 20, '2026-01-29 08:00:00', '2026-02-05 08:00:00', 7, 4550.00, 2, '家庭旅游'),

-- 已支付待取车订单
('RO20260131000001', 2, 2, '2026-02-01 10:00:00', '2026-02-03 10:00:00', 2, 320.00, 1, '明天取车'),
('RO20260131000002', 3, 7, '2026-02-02 14:00:00', '2026-02-07 14:00:00', 5, 1450.00, 1, '提前预订'),
('RO20260131000003', 4, 13, '2026-02-03 09:00:00', '2026-02-08 09:00:00', 5, 4000.00, 1, '商务用车'),

-- 待支付订单
('RO20260131000004', 5, 4, '2026-02-05 14:00:00', '2026-02-10 14:00:00', 5, 900.00, 0, '等待支付'),
('RO20260131000005', 6, 12, '2026-02-06 10:00:00', '2026-02-11 10:00:00', 5, 2750.00, 0, '等待支付'),

-- 已取消订单
('RO20260125000001', 7, 9, '2026-01-26 10:00:00', '2026-01-28 10:00:00', 2, 1000.00, 4, '用户主动取消');

-- 插入支付记录
INSERT INTO `payment` (`order_id`, `payment_no`, `amount`, `payment_method`, `status`, `payment_time`) VALUES
-- 已完成的支付
(1, 'PAY20260115000001', 300.00, 1, 1, '2026-01-15 09:45:00'),
(2, 'PAY20260118000001', 1400.00, 2, 1, '2026-01-18 13:50:00'),
(3, 'PAY20260120000001', 900.00, 1, 1, '2026-01-20 08:55:00'),
(4, 'PAY20260122000001', 465.00, 2, 1, '2026-01-22 14:50:00'),
(5, 'PAY20260128000001', 2600.00, 1, 1, '2026-01-28 09:55:00'),
(6, 'PAY20260129000001', 4550.00, 1, 1, '2026-01-29 07:55:00'),
(7, 'PAY20260131000001', 320.00, 1, 1, '2026-01-31 09:55:00'),
(8, 'PAY20260131000002', 1450.00, 2, 1, '2026-01-31 13:55:00'),
(9, 'PAY20260131000003', 4000.00, 1, 1, '2026-01-31 08:55:00'),
-- 待支付
(10, 'PAY20260131000004', 900.00, 1, 0, NULL),
(11, 'PAY20260131000005', 2750.00, 1, 0, NULL);

-- ================================
-- 查询统计信息
-- ================================
SELECT '数据库初始化完成！' AS message;
SELECT COUNT(*) AS '用户总数' FROM sys_user;
SELECT COUNT(*) AS '车辆总数' FROM vehicle;
SELECT COUNT(*) AS '车辆分类数' FROM vehicle_category;
SELECT COUNT(*) AS '订单总数' FROM rental_order;
