-- ============================================
-- JasperReports Demo - MySQL Database Schema
-- ============================================
-- 目标数据库: MySQL 8.0+
-- 字符集: utf8mb4 (支持完整 Unicode 包括 emoji)
-- 排序规则: utf8mb4_unicode_ci
-- 创建时间: 2026-05-28
-- 特点: 表名/字段名全部使用小写，脚本可重复执行
-- ============================================

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS `jasperdemo`
    CHARACTER SET = 'utf8mb4'
    COLLATE = 'utf8mb4_unicode_ci';

-- 使用数据库
USE `jasperdemo`;

-- 设置客户端字符集
SET NAMES utf8mb4;

-- 临时禁用外键检查，便于删除表
SET FOREIGN_KEY_CHECKS = 0;

-- 清理已有数据（如果存在），注意依赖顺序：先删除子表，后删除父表
DROP TABLE IF EXISTS `salary_records`;
DROP TABLE IF EXISTS `attendance_records`;
DROP TABLE IF EXISTS `departments`;
DROP TABLE IF EXISTS `employees`;

-- 重新启用外键检查
SET FOREIGN_KEY_CHECKS = 1;

-- ============================================
-- 1. 员工表 (employees)
-- 对应实体类: com.example.jasperdemo.model.Employee
-- 字段数: 16个
-- ============================================
CREATE TABLE `employees` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `emp_no` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '员工工号',
  `name` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '员工姓名',
  `email` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '邮箱地址',
  `phone` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '联系电话',
  `gender` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '性别(M/F)',
  `birth_date` date DEFAULT NULL COMMENT '出生日期',
  `department_id` bigint DEFAULT NULL COMMENT '部门ID',
  `position` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '职位名称',
  `salary` decimal(10,2) NOT NULL COMMENT '薪资',
  `hire_date` date NOT NULL COMMENT '入职日期',
  `address` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '居住地址',
  `status` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT 'ACTIVE' COMMENT '状态(ACTIVE/INACTIVE/RESIGNED)',
  `avatar_url` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '头像URL',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_email` (`email`),
  KEY `idx_emp_no` (`emp_no`),
  KEY `idx_department_id` (`department_id`),
  KEY `idx_position` (`position`),
  KEY `idx_salary` (`salary`),
  KEY `idx_hire_date` (`hire_date`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='员工信息表';

-- ============================================
-- 2. 部门表 (departments)
-- 对应实体类: com.example.jasperdemo.model.Department
-- ============================================
CREATE TABLE `departments` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '部门ID',
  `name` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '部门名称',
  `description` varchar(1000) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '部门描述',
  `manager_name` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '部门经理姓名',
  `budget` decimal(12,2) DEFAULT NULL COMMENT '年度预算',
  `created_date` date DEFAULT (curdate()) COMMENT '创建日期',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='部门信息表';

-- ============================================
-- 3. 考勤记录表 (attendance_records)
-- 对应实体类: com.example.jasperdemo.model.AttendanceRecord
-- ============================================
CREATE TABLE `attendance_records` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `employee_id` bigint NOT NULL COMMENT '员工ID',
  `check_in_time` datetime NOT NULL COMMENT '签到时间',
  `check_out_time` datetime DEFAULT NULL COMMENT '签退时间',
  `work_hours` decimal(4,2) DEFAULT NULL COMMENT '工作时长（小时）',
  `status` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '状态：NORMAL/LATE/OVERTIME/ABSENT',
  `remarks` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_employee_id` (`employee_id`),
  KEY `idx_check_in_time` (`check_in_time`),
  CONSTRAINT `fk_attendance_employee` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='员工考勤记录表';

-- ============================================
-- 4. 薪资记录表 (salary_records)
-- 对应实体类: com.example.jasperdemo.model.SalaryRecord
-- ============================================
CREATE TABLE `salary_records` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `employee_id` bigint NOT NULL COMMENT '员工ID',
  `pay_period_start` date NOT NULL COMMENT '薪资周期开始日期',
  `pay_period_end` date NOT NULL COMMENT '薪资周期结束日期',
  `base_salary` decimal(10,2) NOT NULL COMMENT '基本工资',
  `bonus` decimal(10,2) DEFAULT '0.00' COMMENT '奖金',
  `overtime_pay` decimal(10,2) DEFAULT '0.00' COMMENT '加班费',
  `deductions` decimal(10,2) DEFAULT '0.00' COMMENT '扣除项（社保等）',
  `tax` decimal(10,2) DEFAULT '0.00' COMMENT '个人所得税',
  `net_salary` decimal(10,2) NOT NULL COMMENT '实发工资',
  `pay_date` date NOT NULL COMMENT '发放日期',
  PRIMARY KEY (`id`),
  KEY `idx_employee_id` (`employee_id`),
  KEY `idx_pay_period` (`pay_period_start`,`pay_period_end`),
  CONSTRAINT `fk_salary_employee` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='薪资发放记录表';
-- ============================================
-- 插入示例数据
-- ============================================


-- 插入员工数据（10条示例记录 - 完整的16个字段）
INSERT INTO `employees` (`emp_no`, `name`, `email`, `phone`, `gender`, `birth_date`, `department_id`, `position`, `salary`, `hire_date`, `address`, `status`) VALUES
('EMP001', 'John Doe', 'john.doe@company.com', '138-0001-0001', 'M', '1990-05-15', 1, 'Senior Developer', 75000.00, '2022-01-15', '123 Main St, City, State', 'ACTIVE'),
('EMP002', 'Jane Smith', 'jane.smith@company.com', '138-0002-0002', 'F', '1988-08-22', 2, 'Marketing Manager', 65000.00, '2021-06-10', '456 Oak Ave, City, State', 'ACTIVE'),
('EMP003', 'Bob Johnson', 'bob.johnson@company.com', '138-0003-0003', 'M', '1985-03-10', 1, 'Tech Lead', 80000.00, '2020-03-20', '789 Pine Rd, City, State', 'ACTIVE'),
('EMP004', 'Alice Brown', 'alice.brown@company.com', '138-0004-0004', 'F', '1992-11-30', 3, 'HR Specialist', 60000.00, '2023-02-05', '321 Elm St, City, State', 'ACTIVE'),
('EMP005', 'Charlie Wilson', 'charlie.wilson@company.com', '138-0005-0005', 'M', '1987-07-18', 4, 'Sales Representative', 70000.00, '2021-11-30', '654 Maple Dr, City, State', 'ACTIVE'),
('EMP006', 'Diana Lee', 'diana.lee@company.com', '138-0006-0006', 'F', '1995-04-25', 1, 'Software Engineer', 72000.00, '2023-05-01', '987 Cedar Ln, City, State', 'ACTIVE'),
('EMP007', 'Edward Chen', 'edward.chen@company.com', '138-0007-0007', 'M', '1991-09-12', 1, 'Full Stack Developer', 68000.00, '2022-08-15', '246 Birch Ct, City, State', 'ACTIVE'),
('EMP008', 'Fiona Wang', 'fiona.wang@company.com', '138-0008-0008', 'F', '1993-12-03', 2, 'Content Strategist', 55000.00, '2023-01-10', '135 Walnut Way, City, State', 'ACTIVE'),
('EMP009', 'George Zhang', 'george.zhang@company.com', '138-0009-0009', 'M', '1989-06-28', 1, 'DevOps Engineer', 78000.00, '2021-09-05', '864 Spruce St, City, State', 'ACTIVE'),
('EMP010', 'Hannah Liu', 'hannah.liu@company.com', '138-0010-0010', 'F', '1994-02-14', 3, 'Recruiter', 52000.00, '2023-06-20', '792 Ash Ave, City, State', 'ACTIVE');

-- 插入部门数据
INSERT INTO `jasperdemo`.`departments` (`id`, `name`, `description`, `manager_name`, `budget`, `created_date`) VALUES (1, 'Engineering', '软件开发与技术支持部门', 'Bob Johnson', 500000.00, '2026-05-29');
INSERT INTO `jasperdemo`.`departments` (`id`, `name`, `description`, `manager_name`, `budget`, `created_date`) VALUES (2, 'Marketing', '市场推广与品牌管理部门', 'Jane Smith', 300000.00, '2026-05-29');
INSERT INTO `jasperdemo`.`departments` (`id`, `name`, `description`, `manager_name`, `budget`, `created_date`) VALUES (3, 'HR', '人力资源与行政管理部门', 'Alice Brown', 200000.00, '2026-05-29');
INSERT INTO `jasperdemo`.`departments` (`id`, `name`, `description`, `manager_name`, `budget`, `created_date`) VALUES (4, 'Sales', '销售与客户关系管理部门', 'Charlie Lee', 400000.00, '2026-05-29');


-- 插入考勤记录示例数据（最近一周的考勤）
INSERT INTO `jasperdemo`.`attendance_records` (`id`, `employee_id`, `check_in_time`, `check_out_time`, `work_hours`, `status`, `remarks`) VALUES (1, 1, '2026-05-22 08:55:00', '2026-05-22 18:02:00', 9.12, 'NORMAL', '');
INSERT INTO `jasperdemo`.`attendance_records` (`id`, `employee_id`, `check_in_time`, `check_out_time`, `work_hours`, `status`, `remarks`) VALUES (2, 1, '2026-05-23 09:10:00', '2026-05-22 18:30:00', 9.33, 'LATE', '迟到15分钟');
INSERT INTO `jasperdemo`.`attendance_records` (`id`, `employee_id`, `check_in_time`, `check_out_time`, `work_hours`, `status`, `remarks`) VALUES (3, 1, '2026-05-24 08:45:00', '2026-05-24 19:15:00', 10.50, 'OVERTIME', '项目紧急加班');
INSERT INTO `jasperdemo`.`attendance_records` (`id`, `employee_id`, `check_in_time`, `check_out_time`, `work_hours`, `status`, `remarks`) VALUES (4, 2, '2026-05-22 09:00:00', '2026-05-22 18:00:00', 9.00, 'NORMAL', '');
INSERT INTO `jasperdemo`.`attendance_records` (`id`, `employee_id`, `check_in_time`, `check_out_time`, `work_hours`, `status`, `remarks`) VALUES (5, 2, '2026-05-23 08:58:00', '2026-05-23 18:05:00', 9.12, 'NORMAL', '');
INSERT INTO `jasperdemo`.`attendance_records` (`id`, `employee_id`, `check_in_time`, `check_out_time`, `work_hours`, `status`, `remarks`) VALUES (6, 3, '2026-05-22 08:50:00', '2026-05-22 18:45:00', 9.92, 'OVERTIME', '代码审查加班');
INSERT INTO `jasperdemo`.`attendance_records` (`id`, `employee_id`, `check_in_time`, `check_out_time`, `work_hours`, `status`, `remarks`) VALUES (7, 3, '2026-05-23 09:20:00', '2026-05-23 19:00:00', 9.67, 'LATE', '会议延误');
INSERT INTO `jasperdemo`.`attendance_records` (`id`, `employee_id`, `check_in_time`, `check_out_time`, `work_hours`, `status`, `remarks`) VALUES (8, 4, '2026-05-22 09:00:00', '2026-05-22 17:58:00', 8.97, 'NORMAL', '');
INSERT INTO `jasperdemo`.`attendance_records` (`id`, `employee_id`, `check_in_time`, `check_out_time`, `work_hours`, `status`, `remarks`) VALUES (9, 4, '2026-05-23 08:55:00', '2026-05-23 18:02:00', 9.12, 'NORMAL', '');
INSERT INTO `jasperdemo`.`attendance_records` (`id`, `employee_id`, `check_in_time`, `check_out_time`, `work_hours`, `status`, `remarks`) VALUES (10, 5, '2026-05-22 08:48:00', '2026-05-22 18:10:00', 9.37, 'NORMAL', '');
INSERT INTO `jasperdemo`.`attendance_records` (`id`, `employee_id`, `check_in_time`, `check_out_time`, `work_hours`, `status`, `remarks`) VALUES (11, 5, '2026-05-23 09:15:00', '2026-05-23 18:45:00', 9.50, 'LATE', '交通拥堵');


-- 插入薪资记录示例数据（2026年5月份薪资）
INSERT INTO `jasperdemo`.`salary_records` (`id`, `employee_id`, `pay_period_start`, `pay_period_end`, `base_salary`, `bonus`, `overtime_pay`, `deductions`, `tax`, `net_salary`, `pay_date`) VALUES (1, 1, '2026-05-01', '2026-05-31', 6250.00, 1500.00, 450.00, 800.00, 950.00, 6450.00, '2026-05-28');
INSERT INTO `jasperdemo`.`salary_records` (`id`, `employee_id`, `pay_period_start`, `pay_period_end`, `base_salary`, `bonus`, `overtime_pay`, `deductions`, `tax`, `net_salary`, `pay_date`) VALUES (2, 2, '2026-05-01', '2026-05-31', 5416.67, 1200.00, 0.00, 650.00, 720.00, 5246.67, '2026-05-28');
INSERT INTO `jasperdemo`.`salary_records` (`id`, `employee_id`, `pay_period_start`, `pay_period_end`, `base_salary`, `bonus`, `overtime_pay`, `deductions`, `tax`, `net_salary`, `pay_date`) VALUES (3, 3, '2026-05-01', '2026-05-31', 6666.67, 2500.00, 600.00, 900.00, 1150.00, 7716.67, '2026-05-28');
INSERT INTO `jasperdemo`.`salary_records` (`id`, `employee_id`, `pay_period_start`, `pay_period_end`, `base_salary`, `bonus`, `overtime_pay`, `deductions`, `tax`, `net_salary`, `pay_date`) VALUES (4, 4, '2026-05-01', '2026-05-31', 5000.00, 800.00, 0.00, 550.00, 620.00, 4630.00, '2026-05-28');
INSERT INTO `jasperdemo`.`salary_records` (`id`, `employee_id`, `pay_period_start`, `pay_period_end`, `base_salary`, `bonus`, `overtime_pay`, `deductions`, `tax`, `net_salary`, `pay_date`) VALUES (5, 5, '2026-05-01', '2026-05-31', 5833.33, 1800.00, 225.00, 720.00, 870.00, 6268.33, '2026-05-28');

-- ============================================
-- 验证数据插入结果（MySQL语法）
-- ============================================
SELECT '✅ 数据库初始化完成' AS status,
       (SELECT COUNT(*) FROM `departments`) AS departments_count,
       (SELECT COUNT(*) FROM `employees`) AS employees_count,
       (SELECT COUNT(*) FROM `attendance_records`) AS attendance_count,
       (SELECT COUNT(*) FROM `salary_records`) AS salary_count;