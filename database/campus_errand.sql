-- =============================================
-- 校园跑腿服务平台 - 数据库脚本
-- 数据库: MySQL
-- 创建时间: 2025-03
-- =============================================

CREATE DATABASE IF NOT EXISTS campus_errand DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE campus_errand;

-- =============================================
-- 系统管理相关表
-- =============================================

-- 用户表
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码(加密存储)',
    pay_password VARCHAR(100) COMMENT '支付密码(加密存储)',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(500) COMMENT '头像路径',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(500) COMMENT '备注'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- 角色表
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(500) COMMENT '备注'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 菜单表
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '菜单ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID',
    menu_name VARCHAR(50) NOT NULL COMMENT '菜单名称',
    menu_type TINYINT DEFAULT 1 COMMENT '菜单类型: 1-目录 2-菜单 3-按钮',
    path VARCHAR(200) COMMENT '路由路径',
    component VARCHAR(200) COMMENT '组件路径',
    icon VARCHAR(100) COMMENT '菜单图标',
    sort_order INT DEFAULT 0 COMMENT '排序',
    visible TINYINT DEFAULT 1 COMMENT '是否可见: 0-隐藏 1-显示',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(500) COMMENT '备注'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- 用户角色关联表
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_role (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 角色菜单关联表
DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_role_menu (role_id, menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- =============================================
-- 业务相关表
-- =============================================

-- 跑腿任务表
DROP TABLE IF EXISTS task;
CREATE TABLE task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '任务ID',
    user_id BIGINT NOT NULL COMMENT '发布用户ID',
    title VARCHAR(100) NOT NULL COMMENT '任务标题',
    description TEXT COMMENT '任务描述',
    task_type VARCHAR(20) DEFAULT 'delivery' COMMENT '任务类型: delivery-代取快递 express-代寄快递 buy-代购 other-其他',
    reward DECIMAL(10,2) NOT NULL COMMENT '酬金',
    pickup_address VARCHAR(200) COMMENT '取件地址',
    pickup_latitude DECIMAL(10,6) COMMENT '取件纬度',
    pickup_longitude DECIMAL(10,6) COMMENT '取件经度',
    delivery_address VARCHAR(200) COMMENT '送达地址',
    delivery_latitude DECIMAL(10,6) COMMENT '送达纬度',
    delivery_longitude DECIMAL(10,6) COMMENT '送达经度',
    status TINYINT DEFAULT 0 COMMENT '状态: 0-待接单 1-已接单 2-进行中 3-已完成 4-已取消',
    accepter_id BIGINT COMMENT '接单跑腿员ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    accept_time DATETIME COMMENT '接单时间',
    complete_time DATETIME COMMENT '完成时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='跑腿任务表';

-- 订单表
DROP TABLE IF EXISTS `order`;
CREATE TABLE `order` (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单编号',
    task_id BIGINT NOT NULL COMMENT '任务ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    accepter_id BIGINT NOT NULL COMMENT '跑腿员ID',
    amount DECIMAL(10,2) NOT NULL COMMENT '订单金额',
    status TINYINT DEFAULT 0 COMMENT '状态: 0-待支付 1-进行中 2-已完成 3-已退款 4-已取消',
    verify_code VARCHAR(6) COMMENT '核销码(支付后生成)',
    complete_photo VARCHAR(500) COMMENT '完成凭证照片URL',
    runner_latitude DECIMAL(10,6) COMMENT '跑腿员实时纬度',
    runner_longitude DECIMAL(10,6) COMMENT '跑腿员实时经度',
    location_update_time DATETIME COMMENT '位置最后更新时间',
    pay_time DATETIME COMMENT '支付时间',
    complete_time DATETIME COMMENT '完成时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 评价表
DROP TABLE IF EXISTS evaluation;
CREATE TABLE evaluation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评价ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    task_id BIGINT NOT NULL COMMENT '任务ID',
    user_id BIGINT NOT NULL COMMENT '评价用户ID',
    accepter_id BIGINT NOT NULL COMMENT '被评价跑腿员ID',
    score TINYINT NOT NULL COMMENT '评分 1-5',
    content TEXT COMMENT '评价内容',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价表';

-- 用户钱包表
DROP TABLE IF EXISTS user_wallet;
CREATE TABLE user_wallet (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL UNIQUE COMMENT '用户ID',
    balance DECIMAL(10,2) DEFAULT 0.00 COMMENT '余额',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户钱包表';

-- 钱包流水表
DROP TABLE IF EXISTS wallet_log;
CREATE TABLE wallet_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    type TINYINT NOT NULL COMMENT '类型: 1-充值 2-提现 3-支付 4-收入 5-退款',
    amount DECIMAL(10,2) NOT NULL COMMENT '金额',
    balance_after DECIMAL(10,2) NOT NULL COMMENT '变动后余额',
    description VARCHAR(200) COMMENT '描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='钱包流水表';

-- =============================================
-- 初始化数据 - 菜单(隐藏菜单管理选项在分配菜单中)
-- =============================================
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, icon, sort_order, visible, status, remark) VALUES
(1, 0, '首页', 1, '/dashboard', 'Layout', 'el-icon-s-home', 0, 1, 1, '首页'),
(2, 1, '数据统计', 2, 'index', 'dashboard/index', 'el-icon-data-analysis', 0, 1, 1, '数据统计'),
(3, 0, '系统管理', 1, '/system', 'Layout', 'el-icon-setting', 1, 1, 1, '系统管理'),
(4, 3, '用户管理', 2, 'user', 'system/user/index', 'el-icon-user', 0, 1, 1, '用户管理'),
(5, 3, '角色管理', 2, 'role', 'system/role/index', 'el-icon-s-custom', 1, 1, 1, '角色管理'),
(6, 3, '菜单管理', 2, 'menu', 'system/menu/index', 'el-icon-menu', 2, 1, 1, '菜单管理'),
(7, 0, '跑腿管理', 1, '/errand', 'Layout', 'el-icon-s-order', 2, 1, 1, '跑腿管理'),
(8, 7, '任务管理', 2, 'task', 'errand/task/index', 'el-icon-document', 0, 1, 1, '任务管理'),
(9, 7, '订单管理', 2, 'order', 'errand/order/index', 'el-icon-shopping-cart-full', 1, 1, 1, '订单管理'),
(10, 7, '评价管理', 2, 'evaluation', 'errand/evaluation/index', 'el-icon-chat-dot-round', 2, 1, 1, '评价管理');

-- 初始化角色
INSERT INTO sys_role (id, role_name, role_code, status, remark) VALUES
(1, '超级管理员', 'admin', 1, '拥有所有权限'),
(2, '运营人员', 'operator', 1, '运营管理权限');

-- 初始化管理员用户 密码: 123456 (BCrypt加密)
INSERT INTO sys_user (id, username, password, nickname, status, create_time) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '超级管理员', 1, '2025-01-15 09:23:45'),
(2, 'operator', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '运营人员', 1, '2025-02-03 14:30:22');

-- 初始化钱包
INSERT INTO user_wallet (user_id, balance) VALUES (1, 100.00), (2, 50.00);

-- 用户角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1), (2, 2);

-- 超级管理员拥有所有菜单
INSERT INTO sys_role_menu (role_id, menu_id) 
SELECT 1, id FROM sys_menu;

-- 运营人员拥有除菜单管理外的权限 (隐藏菜单管理)
INSERT INTO sys_role_menu (role_id, menu_id) 
SELECT 2, id FROM sys_menu WHERE id != 6;

-- =============================================
-- 测试数据 - 使用相对日期，确保近7天图表有数据
-- =============================================

-- 跑腿任务测试数据
INSERT INTO task (user_id, title, description, task_type, reward, pickup_address, pickup_latitude, pickup_longitude, delivery_address, delivery_latitude, delivery_longitude, status, accepter_id, create_time, accept_time, complete_time) VALUES
(1, '代取快递', '顺丰快递，菜鸟驿站3号柜', 'delivery', 5.00, '东区菜鸟驿站', 36.0078, 103.9640, '西区宿舍楼A栋301', 36.0098, 103.9670, 3, 2, DATE_SUB(NOW(), INTERVAL 20 DAY), DATE_SUB(NOW(), INTERVAL 20 DAY) + INTERVAL 15 MINUTE, DATE_SUB(NOW(), INTERVAL 20 DAY) + INTERVAL 2 HOUR),
(1, '代购奶茶', '两杯珍珠奶茶，少糖', 'buy', 8.00, '校门口奶茶店', 36.0065, 103.9630, '图书馆三楼', 36.0090, 103.9658, 3, 2, DATE_SUB(NOW(), INTERVAL 15 DAY), DATE_SUB(NOW(), INTERVAL 15 DAY) + INTERVAL 10 MINUTE, DATE_SUB(NOW(), INTERVAL 15 DAY) + INTERVAL 45 MINUTE),
(2, '代寄快递', '寄往北京，文件', 'express', 15.00, '宿舍楼B栋', 36.0095, 103.9662, '校门口顺丰网点', 36.0062, 103.9625, 2, 1, DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 10 DAY) + INTERVAL 30 MINUTE, NULL),
(2, '代取外卖', '美团外卖，东门取', 'delivery', 3.00, '东门', 36.0070, 103.9680, '教学楼C栋205', 36.0092, 103.9655, 3, 1, DATE_SUB(NOW(), INTERVAL 6 DAY), DATE_SUB(NOW(), INTERVAL 6 DAY) + INTERVAL 5 MINUTE, DATE_SUB(NOW(), INTERVAL 6 DAY) + INTERVAL 1 HOUR),
(1, '代打印资料', '打印20页，双面', 'other', 6.00, '打印店', 36.0085, 103.9650, '宿舍楼D栋402', 36.0105, 103.9685, 0, NULL, DATE_SUB(NOW(), INTERVAL 5 DAY), NULL, NULL),
(1, '代取快递', '中通快递', 'delivery', 4.00, '西区菜鸟驿站', 36.0078, 103.9640, '东区宿舍', 36.0100, 103.9675, 3, 2, DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY) + INTERVAL 15 MINUTE, DATE_SUB(NOW(), INTERVAL 4 DAY) + INTERVAL 1 HOUR),
(2, '代购零食', '薯片、可乐', 'buy', 10.00, '校内超市', 36.0082, 103.9648, '体育馆', 36.0110, 103.9690, 0, NULL, DATE_SUB(NOW(), INTERVAL 3 DAY), NULL, NULL),
(2, '代取快递', '圆通快递', 'delivery', 5.00, '北区驿站', 36.0112, 103.9695, '南区宿舍', 36.0068, 103.9635, 3, 1, DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY) + INTERVAL 15 MINUTE, DATE_SUB(NOW(), INTERVAL 2 DAY) + INTERVAL 1 HOUR),
(1, '代寄文件', '寄往上海', 'express', 12.00, '行政楼', 36.0088, 103.9652, '校门口', 36.0062, 103.9625, 3, 2, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY) + INTERVAL 20 MINUTE, DATE_SUB(NOW(), INTERVAL 1 DAY) + INTERVAL 2 HOUR),
(2, '代购早餐', '包子豆浆', 'buy', 6.00, '食堂', 36.0080, 103.9645, '教学楼', 36.0092, 103.9655, 2, 1, DATE_SUB(NOW(), INTERVAL 12 HOUR), DATE_SUB(NOW(), INTERVAL 12 HOUR) + INTERVAL 5 MINUTE, NULL);

-- 订单测试数据
INSERT INTO `order` (order_no, task_id, user_id, accepter_id, amount, status, verify_code, pay_time, create_time) VALUES
('ORD000001', 1, 1, 2, 5.00, 2, '836291', DATE_SUB(NOW(), INTERVAL 20 DAY) + INTERVAL 16 MINUTE, DATE_SUB(NOW(), INTERVAL 20 DAY) + INTERVAL 15 MINUTE),
('ORD000002', 2, 1, 2, 8.00, 2, '472058', DATE_SUB(NOW(), INTERVAL 15 DAY) + INTERVAL 11 MINUTE, DATE_SUB(NOW(), INTERVAL 15 DAY) + INTERVAL 10 MINUTE),
('ORD000003', 4, 2, 1, 3.00, 2, '159374', DATE_SUB(NOW(), INTERVAL 6 DAY) + INTERVAL 6 MINUTE, DATE_SUB(NOW(), INTERVAL 6 DAY) + INTERVAL 5 MINUTE),
('ORD000004', 6, 1, 2, 4.00, 2, '628403', DATE_SUB(NOW(), INTERVAL 4 DAY) + INTERVAL 16 MINUTE, DATE_SUB(NOW(), INTERVAL 4 DAY) + INTERVAL 15 MINUTE),
('ORD000005', 8, 2, 1, 5.00, 1, '741596', DATE_SUB(NOW(), INTERVAL 2 DAY) + INTERVAL 16 MINUTE, DATE_SUB(NOW(), INTERVAL 2 DAY) + INTERVAL 15 MINUTE),
('ORD000006', 9, 1, 2, 12.00, 2, '305827', DATE_SUB(NOW(), INTERVAL 1 DAY) + INTERVAL 21 MINUTE, DATE_SUB(NOW(), INTERVAL 1 DAY) + INTERVAL 20 MINUTE),
('ORD000007', 10, 2, 1, 6.00, 1, '582037', DATE_SUB(NOW(), INTERVAL 12 HOUR) + INTERVAL 6 MINUTE, DATE_SUB(NOW(), INTERVAL 12 HOUR) + INTERVAL 5 MINUTE);

-- 钱包流水测试数据
INSERT INTO wallet_log (user_id, type, amount, balance_after, description, create_time) VALUES
(1, 1, 100.00, 100.00, '账户充值', DATE_SUB(NOW(), INTERVAL 25 DAY)),
(2, 1, 50.00, 50.00, '账户充值', DATE_SUB(NOW(), INTERVAL 25 DAY));

-- 评价测试数据
INSERT INTO evaluation (order_id, task_id, user_id, accepter_id, score, content, create_time) VALUES
(1, 1, 1, 2, 5, '非常快，服务态度好！', DATE_SUB(NOW(), INTERVAL 20 DAY) + INTERVAL 3 HOUR),
(2, 2, 1, 2, 5, '奶茶还是热的，很满意', DATE_SUB(NOW(), INTERVAL 15 DAY) + INTERVAL 1 HOUR),
(3, 4, 2, 1, 4, '速度可以，包装完好', DATE_SUB(NOW(), INTERVAL 6 DAY) + INTERVAL 2 HOUR),
(4, 6, 1, 2, 5, '准时送达，好评', DATE_SUB(NOW(), INTERVAL 4 DAY) + INTERVAL 2 HOUR),
(6, 9, 1, 2, 5, '专业高效，推荐', DATE_SUB(NOW(), INTERVAL 1 DAY) + INTERVAL 3 HOUR);
