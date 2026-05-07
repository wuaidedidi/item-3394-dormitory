SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS dormitory CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE dormitory;

-- 系统用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
    real_name VARCHAR(50) COMMENT '真实姓名',
    role VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色: ADMIN/USER',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1启用 0禁用',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';

-- 宿舍楼表
CREATE TABLE IF NOT EXISTS building (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '楼栋名称',
    total_floors INT NOT NULL COMMENT '总楼层数',
    description VARCHAR(500) COMMENT '描述',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='宿舍楼表';

-- 房间表
CREATE TABLE IF NOT EXISTS room (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    building_id BIGINT NOT NULL COMMENT '所属楼栋ID',
    room_number VARCHAR(20) NOT NULL COMMENT '房间号',
    floor INT NOT NULL COMMENT '所在楼层',
    capacity INT NOT NULL DEFAULT 4 COMMENT '容纳人数',
    current_count INT NOT NULL DEFAULT 0 COMMENT '当前入住人数',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1可用 0已满 2维修中',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    CONSTRAINT fk_room_building FOREIGN KEY (building_id) REFERENCES building(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='房间表';

-- 学生表
CREATE TABLE IF NOT EXISTS student (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_no VARCHAR(30) NOT NULL UNIQUE COMMENT '学号',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    gender VARCHAR(10) NOT NULL DEFAULT '男' COMMENT '性别',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    class_name VARCHAR(50) COMMENT '班级',
    major VARCHAR(100) COMMENT '专业',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学生表';

-- 住宿记录表
CREATE TABLE IF NOT EXISTS accommodation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL COMMENT '学生ID',
    room_id BIGINT NOT NULL COMMENT '房间ID',
    check_in_date DATE NOT NULL COMMENT '入住日期',
    check_out_date DATE COMMENT '退宿日期',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1在住 0已退宿',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    CONSTRAINT fk_accommodation_student FOREIGN KEY (student_id) REFERENCES student(id),
    CONSTRAINT fk_accommodation_room FOREIGN KEY (room_id) REFERENCES room(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='住宿记录表';

-- ===================== 种子数据 =====================

-- 管理员用户 (密码由DataInitializer在启动时用BCrypt加密)
INSERT INTO sys_user (username, password, real_name, role, status, email, phone) VALUES
('admin', 'PENDING_BCRYPT', '系统管理员', 'ADMIN', 1, 'admin@dormitory.com', '13800000000');

-- 宿舍楼数据
INSERT INTO building (id, name, total_floors, description) VALUES
(1, '1号宿舍楼', 6, '男生宿舍，位于校园东区，配备独立卫浴'),
(2, '2号宿舍楼', 5, '女生宿舍，位于校园西区，配备空调和热水器'),
(3, '3号宿舍楼', 6, '研究生宿舍，位于校园北区，双人间为主');

-- 房间数据
INSERT INTO room (id, building_id, room_number, floor, capacity, current_count, status) VALUES
(1, 1, '101', 1, 4, 2, 1),
(2, 1, '102', 1, 4, 0, 1),
(3, 1, '201', 2, 6, 1, 1),
(4, 1, '202', 2, 4, 0, 1),
(5, 1, '301', 3, 4, 1, 1),
(6, 2, '101', 1, 4, 1, 1),
(7, 2, '102', 1, 4, 1, 1),
(8, 2, '201', 2, 4, 0, 1),
(9, 3, '101', 1, 2, 1, 1),
(10, 3, '201', 2, 2, 1, 1),
(11, 3, '301', 3, 2, 0, 1),
(12, 1, '302', 3, 4, 0, 2);

-- 学生数据
INSERT INTO student (id, student_no, name, gender, phone, email, class_name, major) VALUES
(1, '2021001', '张三', '男', '13900000001', 'zhangsan@stu.edu.cn', '计科2101班', '计算机科学与技术'),
(2, '2021002', '李四', '男', '13900000002', 'lisi@stu.edu.cn', '软件2101班', '软件工程'),
(3, '2021003', '王五', '女', '13900000003', 'wangwu@stu.edu.cn', '信安2101班', '信息安全'),
(4, '2021004', '赵六', '男', '13900000004', 'zhaoliu@stu.edu.cn', 'AI2101班', '人工智能'),
(5, '2021005', '孙七', '女', '13900000005', 'sunqi@stu.edu.cn', '数科2101班', '数据科学与大数据技术'),
(6, '2021006', '周八', '男', '13900000006', 'zhouba@stu.edu.cn', '网络2101班', '网络工程'),
(7, '2021007', '吴九', '女', '13900000007', 'wujiu@stu.edu.cn', '物联网2101班', '物联网工程'),
(8, '2021008', '郑十', '男', '13900000008', 'zhengshi@stu.edu.cn', '计科2101班', '计算机科学与技术'),
(9, '2022001', '陈一一', '女', '13900000009', 'chenyi@stu.edu.cn', '软件2201班', '软件工程'),
(10, '2022002', '刘二二', '男', '13900000010', 'liuer@stu.edu.cn', 'AI2201班', '人工智能');

-- 住宿记录数据
INSERT INTO accommodation (student_id, room_id, check_in_date, check_out_date, status) VALUES
(1, 1, '2024-09-01', NULL, 1),
(2, 1, '2024-09-01', NULL, 1),
(3, 6, '2024-09-01', NULL, 1),
(4, 3, '2024-09-01', NULL, 1),
(5, 7, '2024-09-01', NULL, 1),
(6, 5, '2024-09-01', NULL, 1),
(7, 9, '2024-09-02', NULL, 1),
(8, 10, '2024-09-02', NULL, 1);
