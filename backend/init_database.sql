-- =============================================
-- 博爱眼科患者诊疗管理系统 - 数据库初始化脚本
-- =============================================

-- 创建数据库
DROP DATABASE IF EXISTS ophthalmology_db;
CREATE DATABASE ophthalmology_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ophthalmology_db;

-- =============================================
-- 1. 用户表
-- =============================================
CREATE TABLE sys_user (
    user_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码（加密存储）',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    phone VARCHAR(20) UNIQUE COMMENT '手机号',
    id_card VARCHAR(18) UNIQUE COMMENT '身份证号',
    gender TINYINT DEFAULT 0 COMMENT '性别：0-未知，1-男，2-女',
    birth_date DATE COMMENT '出生日期',
    address VARCHAR(200) COMMENT '地址',
    role_type TINYINT NOT NULL COMMENT '角色类型：1-患者，2-医生，3-检查技师，4-前台，5-院长',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_phone (phone),
    INDEX idx_role_type (role_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- =============================================
-- 2. 科室表
-- =============================================
CREATE TABLE department (
    dept_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '科室ID',
    dept_name VARCHAR(50) UNIQUE NOT NULL COMMENT '科室名称',
    dept_code VARCHAR(20) UNIQUE NOT NULL COMMENT '科室编码',
    description TEXT COMMENT '科室描述',
    status TINYINT DEFAULT 1 COMMENT '状态：0-注销，1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='科室表';

-- =============================================
-- 3. 医生信息表
-- =============================================
CREATE TABLE doctor_info (
    doctor_id BIGINT PRIMARY KEY COMMENT '医生ID（关联user_id）',
    dept_id BIGINT NOT NULL COMMENT '所属科室ID',
    title VARCHAR(30) COMMENT '职称',
    specialty VARCHAR(200) COMMENT '专长描述',
    work_schedule JSON COMMENT '出诊时间（JSON格式）',
    consultation_fee DECIMAL(10,2) DEFAULT 0.00 COMMENT '挂号费',
    max_appointments INT DEFAULT 50 COMMENT '每日最大预约数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (doctor_id) REFERENCES sys_user(user_id) ON DELETE CASCADE,
    FOREIGN KEY (dept_id) REFERENCES department(dept_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='医生信息表';

-- =============================================
-- 4. 患者信息表
-- =============================================
CREATE TABLE patient_info (
    patient_id BIGINT PRIMARY KEY COMMENT '患者ID（关联user_id）',
    allergy_history TEXT COMMENT '过敏史',
    medical_history TEXT COMMENT '既往病史',
    family_history TEXT COMMENT '家族病史',
    emergency_contact VARCHAR(50) COMMENT '紧急联系人',
    emergency_phone VARCHAR(20) COMMENT '紧急联系电话',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (patient_id) REFERENCES sys_user(user_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='患者信息表';

-- =============================================
-- 5. 预约挂号表
-- =============================================
CREATE TABLE appointment (
    appointment_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '预约ID',
    appointment_no VARCHAR(30) UNIQUE NOT NULL COMMENT '预约号',
    patient_id BIGINT NOT NULL COMMENT '患者ID',
    doctor_id BIGINT NOT NULL COMMENT '医生ID',
    dept_id BIGINT NOT NULL COMMENT '科室ID',
    appointment_date DATE NOT NULL COMMENT '预约日期',
    appointment_time VARCHAR(20) NOT NULL COMMENT '预约时段',
    symptom_desc TEXT COMMENT '症状描述',
    appointment_type TINYINT NOT NULL COMMENT '预约类型：1-在线预约，2-现场挂号',
    status TINYINT DEFAULT 1 COMMENT '状态：1-待就诊，2-已就诊，3-已取消，4-已过期',
    payment_status TINYINT DEFAULT 0 COMMENT '缴费状态：0-未缴费，1-已缴费',
    register_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '挂号时间',
    visit_time DATETIME COMMENT '就诊时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (patient_id) REFERENCES sys_user(user_id) ON DELETE RESTRICT,
    FOREIGN KEY (doctor_id) REFERENCES doctor_info(doctor_id) ON DELETE RESTRICT,
    FOREIGN KEY (dept_id) REFERENCES department(dept_id) ON DELETE RESTRICT,
    INDEX idx_patient_id (patient_id),
    INDEX idx_doctor_id (doctor_id),
    INDEX idx_appointment_date (appointment_date),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='预约挂号表';

-- =============================================
-- 6. 检查项目字典表
-- =============================================
CREATE TABLE exam_item_dict (
    item_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '项目ID',
    item_code VARCHAR(20) UNIQUE NOT NULL COMMENT '项目编码',
    item_name VARCHAR(100) NOT NULL COMMENT '项目名称',
    item_category VARCHAR(50) COMMENT '项目分类',
    price DECIMAL(10,2) NOT NULL COMMENT '项目价格',
    description TEXT COMMENT '项目说明',
    status TINYINT DEFAULT 1 COMMENT '状态：0-停用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_item_code (item_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='检查项目字典表';

-- =============================================
-- 7. 检查申请表
-- =============================================
CREATE TABLE exam_application (
    application_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '申请ID',
    application_no VARCHAR(30) UNIQUE NOT NULL COMMENT '申请单号',
    appointment_id BIGINT NOT NULL COMMENT '预约ID',
    patient_id BIGINT NOT NULL COMMENT '患者ID',
    doctor_id BIGINT NOT NULL COMMENT '开单医生ID',
    exam_item_id BIGINT NOT NULL COMMENT '检查项目ID',
    clinical_diagnosis TEXT COMMENT '临床诊断',
    exam_purpose TEXT COMMENT '检查目的',
    status TINYINT DEFAULT 1 COMMENT '状态：1-待缴费，2-已缴费待检查，3-检查中，4-已完成',
    payment_status TINYINT DEFAULT 0 COMMENT '缴费状态：0-未缴费，1-已缴费',
    report_id BIGINT COMMENT '检查报告ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (appointment_id) REFERENCES appointment(appointment_id) ON DELETE RESTRICT,
    FOREIGN KEY (patient_id) REFERENCES sys_user(user_id) ON DELETE RESTRICT,
    FOREIGN KEY (doctor_id) REFERENCES doctor_info(doctor_id) ON DELETE RESTRICT,
    FOREIGN KEY (exam_item_id) REFERENCES exam_item_dict(item_id) ON DELETE RESTRICT,
    INDEX idx_patient_id (patient_id),
    INDEX idx_doctor_id (doctor_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='检查申请表';

-- =============================================
-- 8. 检查报告表
-- =============================================
CREATE TABLE exam_report (
    report_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '报告ID',
    report_no VARCHAR(30) UNIQUE NOT NULL COMMENT '报告编号',
    application_id BIGINT UNIQUE NOT NULL COMMENT '检查申请ID',
    patient_id BIGINT NOT NULL COMMENT '患者ID',
    exam_item_id BIGINT NOT NULL COMMENT '检查项目ID',
    technician_id BIGINT NOT NULL COMMENT '检查技师ID',
    exam_method VARCHAR(200) COMMENT '检查方法',
    exam_findings TEXT COMMENT '检查所见',
    conclusion TEXT COMMENT '检查结论',
    suggestion TEXT COMMENT '建议',
    exam_time DATETIME NOT NULL COMMENT '检查时间',
    status TINYINT DEFAULT 0 COMMENT '报告状态：0-草稿，1-已提交',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (application_id) REFERENCES exam_application(application_id) ON DELETE RESTRICT,
    FOREIGN KEY (patient_id) REFERENCES sys_user(user_id) ON DELETE RESTRICT,
    FOREIGN KEY (exam_item_id) REFERENCES exam_item_dict(item_id) ON DELETE RESTRICT,
    FOREIGN KEY (technician_id) REFERENCES sys_user(user_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='检查报告表';

-- =============================================
-- 9. 药品表
-- =============================================
CREATE TABLE medicine (
    medicine_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '药品ID',
    medicine_code VARCHAR(30) UNIQUE NOT NULL COMMENT '药品编码',
    medicine_name VARCHAR(100) NOT NULL COMMENT '药品名称',
    medicine_type VARCHAR(50) COMMENT '药品类型',
    specification VARCHAR(50) COMMENT '规格',
    unit VARCHAR(10) COMMENT '单位',
    price DECIMAL(10,2) NOT NULL COMMENT '单价',
    stock_quantity INT DEFAULT 0 COMMENT '库存数量',
    warning_quantity INT DEFAULT 100 COMMENT '预警数量',
    manufacturer VARCHAR(100) COMMENT '生产厂家',
    status TINYINT DEFAULT 1 COMMENT '状态：0-停用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_medicine_code (medicine_code),
    INDEX idx_stock_quantity (stock_quantity)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='药品表';

-- =============================================
-- 10. 处方表
-- =============================================
CREATE TABLE prescription (
    prescription_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '处方ID',
    prescription_no VARCHAR(30) UNIQUE NOT NULL COMMENT '处方编号',
    appointment_id BIGINT NOT NULL COMMENT '预约ID',
    patient_id BIGINT NOT NULL COMMENT '患者ID',
    doctor_id BIGINT NOT NULL COMMENT '开方医生ID',
    diagnosis TEXT NOT NULL COMMENT '诊断结果',
    total_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '处方总金额',
    prescription_type TINYINT DEFAULT 1 COMMENT '处方类型：1-西药，2-中药',
    notes TEXT COMMENT '用药注意事项',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待缴费，1-待取药，2-已取药',
    payment_status TINYINT DEFAULT 0 COMMENT '缴费状态：0-未缴费，1-已缴费',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (appointment_id) REFERENCES appointment(appointment_id) ON DELETE RESTRICT,
    FOREIGN KEY (patient_id) REFERENCES sys_user(user_id) ON DELETE RESTRICT,
    FOREIGN KEY (doctor_id) REFERENCES doctor_info(doctor_id) ON DELETE RESTRICT,
    INDEX idx_patient_id (patient_id),
    INDEX idx_doctor_id (doctor_id),
    INDEX idx_appointment_id (appointment_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='处方表';

-- =============================================
-- 11. 处方明细表
-- =============================================
CREATE TABLE prescription_detail (
    detail_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '明细ID',
    prescription_id BIGINT NOT NULL COMMENT '处方ID',
    medicine_id BIGINT NOT NULL COMMENT '药品ID',
    quantity INT NOT NULL COMMENT '数量',
    dosage VARCHAR(50) COMMENT '用法用量',
    frequency VARCHAR(50) COMMENT '用药频率',
    duration VARCHAR(50) COMMENT '用药时长',
    notes TEXT COMMENT '用药注意事项',
    unit_price DECIMAL(10,2) NOT NULL COMMENT '单价',
    total_price DECIMAL(10,2) NOT NULL COMMENT '小计',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (prescription_id) REFERENCES prescription(prescription_id) ON DELETE CASCADE,
    FOREIGN KEY (medicine_id) REFERENCES medicine(medicine_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='处方明细表';

-- =============================================
-- 12. 缴费记录表
-- =============================================
CREATE TABLE payment_record (
    payment_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '缴费ID',
    payment_no VARCHAR(30) UNIQUE NOT NULL COMMENT '缴费单号',
    patient_id BIGINT NOT NULL COMMENT '患者ID',
    payment_type TINYINT NOT NULL COMMENT '缴费类型：1-挂号费，2-检查费，3-药费',
    related_id BIGINT NOT NULL COMMENT '关联ID',
    amount DECIMAL(10,2) NOT NULL COMMENT '缴费金额',
    payment_method TINYINT NOT NULL COMMENT '支付方式：1-现金，2-支付宝，3-微信，4-银行卡',
    payment_status TINYINT DEFAULT 1 COMMENT '支付状态：1-已支付，2-已退款',
    operator_id BIGINT COMMENT '操作员ID',
    payment_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '缴费时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (patient_id) REFERENCES sys_user(user_id) ON DELETE RESTRICT,
    FOREIGN KEY (operator_id) REFERENCES sys_user(user_id) ON DELETE SET NULL,
    INDEX idx_patient_id (patient_id),
    INDEX idx_payment_time (payment_time),
    INDEX idx_payment_type (payment_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='缴费记录表';

-- =============================================
-- 13. 病历表
-- =============================================
CREATE TABLE medical_record (
    record_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '病历ID',
    appointment_id BIGINT UNIQUE NOT NULL COMMENT '预约ID',
    patient_id BIGINT NOT NULL COMMENT '患者ID',
    doctor_id BIGINT NOT NULL COMMENT '医生ID',
    dept_id BIGINT COMMENT '科室ID',
    chief_complaint TEXT COMMENT '主诉',
    present_illness TEXT COMMENT '现病史',
    physical_exam TEXT COMMENT '体格检查',
    diagnosis TEXT NOT NULL COMMENT '诊断结果',
    treatment_plan TEXT COMMENT '治疗方案',
    doctor_advice TEXT COMMENT '医嘱',
    visit_time DATETIME NOT NULL COMMENT '就诊时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (appointment_id) REFERENCES appointment(appointment_id) ON DELETE RESTRICT,
    FOREIGN KEY (patient_id) REFERENCES sys_user(user_id) ON DELETE RESTRICT,
    FOREIGN KEY (doctor_id) REFERENCES doctor_info(doctor_id) ON DELETE RESTRICT,
    INDEX idx_patient_id (patient_id),
    INDEX idx_doctor_id (doctor_id),
    INDEX idx_visit_time (visit_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='病历表';

-- =============================================
-- 14. 药品入库记录表
-- =============================================
CREATE TABLE medicine_stock_in (
    stock_in_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '入库ID',
    stock_in_no VARCHAR(30) UNIQUE NOT NULL COMMENT '入库单号',
    medicine_id BIGINT NOT NULL COMMENT '药品ID',
    quantity INT NOT NULL COMMENT '入库数量',
    unit_price DECIMAL(10,2) NOT NULL COMMENT '入库单价',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '入库总额',
    supplier VARCHAR(100) COMMENT '供应商',
    batch_no VARCHAR(50) COMMENT '批次号',
    production_date DATE COMMENT '生产日期',
    expiry_date DATE COMMENT '有效期至',
    operator_id BIGINT NOT NULL COMMENT '操作员ID',
    stock_in_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '入库时间',
    remark TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (medicine_id) REFERENCES medicine(medicine_id) ON DELETE RESTRICT,
    FOREIGN KEY (operator_id) REFERENCES sys_user(user_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='药品入库记录表';

-- =============================================
-- 15. 收支统计表
-- =============================================
CREATE TABLE financial_record (
    record_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    record_date DATE NOT NULL COMMENT '记录日期',
    record_type TINYINT NOT NULL COMMENT '类型：1-收入，2-支出',
    category VARCHAR(50) NOT NULL COMMENT '分类',
    amount DECIMAL(10,2) NOT NULL COMMENT '金额',
    description TEXT COMMENT '描述',
    related_id BIGINT COMMENT '关联ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_record_date (record_date),
    INDEX idx_record_type (record_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收支统计表';

-- =============================================
-- 初始化数据
-- =============================================

-- 插入科室数据
INSERT INTO department (dept_name, dept_code, description) VALUES
('眼科门诊', 'DEPT001', '眼科常规门诊'),
('白内障专科', 'DEPT002', '白内障诊疗专科'),
('青光眼专科', 'DEPT003', '青光眼诊疗专科'),
('眼底病专科', 'DEPT004', '眼底病诊疗专科'),
('屈光专科', 'DEPT005', '近视、远视、散光等屈光不正诊疗'),
('小儿眼科', 'DEPT006', '儿童眼病诊疗专科');

-- =============================================
-- 插入用户数据（密码统一为：123456，已使用BCrypt加密）
-- =============================================

-- 1. 院长账号
INSERT INTO sys_user (username, password, real_name, phone, id_card, gender, birth_date, address, role_type, status) VALUES
('admin', '$2a$10$eiuATcBwahK3gddBy6jY7OO3kWqIvWfhqfjHSkIzzqyX1IRa41Eve', '张院长', '13800000001', '110101197001011234', 1, '1970-01-01', '北京市朝阳区博爱路1号', 5, 1);

-- 2. 医生账号（3个医生）
INSERT INTO sys_user (username, password, real_name, phone, id_card, gender, birth_date, address, role_type, status) VALUES
('doctor1', '$2a$10$eiuATcBwahK3gddBy6jY7OO3kWqIvWfhqfjHSkIzzqyX1IRa41Eve', '李医生', '13800000002', '110101198001011234', 1, '1980-01-01', '北京市朝阳区博爱路2号', 2, 1),
('doctor2', '$2a$10$eiuATcBwahK3gddBy6jY7OO3kWqIvWfhqfjHSkIzzqyX1IRa41Eve', '王医生', '13800000003', '110101198501011234', 2, '1985-01-01', '北京市朝阳区博爱路3号', 2, 1),
('doctor3', '$2a$10$eiuATcBwahK3gddBy6jY7OO3kWqIvWfhqfjHSkIzzqyX1IRa41Eve', '刘医生', '13800000004', '110101199001011234', 1, '1990-01-01', '北京市朝阳区博爱路4号', 2, 1);

-- 3. 检查技师账号（2个技师）
INSERT INTO sys_user (username, password, real_name, phone, id_card, gender, birth_date, address, role_type, status) VALUES
('technician1', '$2a$10$eiuATcBwahK3gddBy6jY7OO3kWqIvWfhqfjHSkIzzqyX1IRa41Eve', '赵技师', '13800000005', '110101199201011234', 2, '1992-01-01', '北京市朝阳区博爱路5号', 3, 1),
('technician2', '$2a$10$eiuATcBwahK3gddBy6jY7OO3kWqIvWfhqfjHSkIzzqyX1IRa41Eve', '钱技师', '13800000006', '110101199301011234', 1, '1993-01-01', '北京市朝阳区博爱路6号', 3, 1);

-- 4. 前台账号（2个前台）
INSERT INTO sys_user (username, password, real_name, phone, id_card, gender, birth_date, address, role_type, status) VALUES
('reception1', '$2a$10$eiuATcBwahK3gddBy6jY7OO3kWqIvWfhqfjHSkIzzqyX1IRa41Eve', '孙前台', '13800000007', '110101199401011234', 2, '1994-01-01', '北京市朝阳区博爱路7号', 4, 1),
('reception2', '$2a$10$eiuATcBwahK3gddBy6jY7OO3kWqIvWfhqfjHSkIzzqyX1IRa41Eve', '周前台', '13800000008', '110101199501011234', 2, '1995-01-01', '北京市朝阳区博爱路8号', 4, 1);

-- 5. 患者账号（5个患者）
INSERT INTO sys_user (username, password, real_name, phone, id_card, gender, birth_date, address, role_type, status) VALUES
('patient1', '$2a$10$eiuATcBwahK3gddBy6jY7OO3kWqIvWfhqfjHSkIzzqyX1IRa41Eve', '吴患者', '13800000011', '110101199601011234', 1, '1996-01-01', '北京市朝阳区患者路1号', 1, 1),
('patient2', '$2a$10$eiuATcBwahK3gddBy6jY7OO3kWqIvWfhqfjHSkIzzqyX1IRa41Eve', '郑患者', '13800000012', '110101199701011234', 2, '1997-01-01', '北京市朝阳区患者路2号', 1, 1),
('patient3', '$2a$10$eiuATcBwahK3gddBy6jY7OO3kWqIvWfhqfjHSkIzzqyX1IRa41Eve', '冯患者', '13800000013', '110101199801011234', 1, '1998-01-01', '北京市朝阳区患者路3号', 1, 1),
('patient4', '$2a$10$eiuATcBwahK3gddBy6jY7OO3kWqIvWfhqfjHSkIzzqyX1IRa41Eve', '陈患者', '13800000014', '110101199901011234', 2, '1999-01-01', '北京市朝阳区患者路4号', 1, 1),
('patient5', '$2a$10$eiuATcBwahK3gddBy6jY7OO3kWqIvWfhqfjHSkIzzqyX1IRa41Eve', '褚患者', '13800000015', '110101200001011234', 1, '2000-01-01', '北京市朝阳区患者路5号', 1, 1);

-- =============================================
-- 插入医生信息
-- =============================================
INSERT INTO doctor_info (doctor_id, dept_id, title, specialty, consultation_fee, max_appointments) VALUES
(2, 1, '主任医师', '擅长白内障、青光眼等常见眼病的诊治，从事眼科临床工作30年', 50.00, 50),
(3, 2, '副主任医师', '专注于白内障超声乳化手术，完成手术5000余例', 50.00, 40),
(4, 4, '主治医师', '擅长眼底病诊治，对糖尿病视网膜病变有深入研究', 50.00, 30);

-- =============================================
-- 插入患者信息
-- =============================================
INSERT INTO patient_info (patient_id, allergy_history, medical_history, emergency_contact, emergency_phone) VALUES
(9, '青霉素过敏', '高血压病史5年', '吴家属', '13900000001'),
(10, '无', '无', '郑家属', '13900000002'),
(11, '海鲜过敏', '糖尿病病史3年', '冯家属', '13900000003'),
(12, '无', '无', '陈家属', '13900000004'),
(13, '花粉过敏', '无', '褚家属', '13900000005');

-- 插入检查项目
INSERT INTO exam_item_dict (item_code, item_name, item_category, price, description) VALUES
('EXAM001', '视力检查', '基础检查', 20.00, '常规视力检查'),
('EXAM002', '眼压测量', '基础检查', 30.00, '测量眼内压'),
('EXAM003', '裂隙灯检查', '基础检查', 50.00, '眼前节检查'),
('EXAM004', '眼底检查', '基础检查', 80.00, '散瞳眼底检查'),
('EXAM005', 'OCT检查', '影像检查', 200.00, '光学相干断层扫描'),
('EXAM006', '眼底造影', '影像检查', 300.00, '荧光素眼底血管造影'),
('EXAM007', '角膜地形图', '影像检查', 150.00, '角膜形态检查'),
('EXAM008', '视野检查', '功能检查', 120.00, '视野范围检查'),
('EXAM009', 'A超/B超', '影像检查', 100.00, '眼部超声检查'),
('EXAM010', '验光检查', '基础检查', 50.00, '屈光度检查');

-- 插入常用药品
INSERT INTO medicine (medicine_code, medicine_name, medicine_type, specification, unit, price, stock_quantity, manufacturer) VALUES
('MED001', '左氧氟沙星滴眼液', '抗生素类', '5ml:15mg', '瓶', 12.50, 500, '某某制药'),
('MED002', '玻璃酸钠滴眼液', '人工泪液', '5ml:5mg', '瓶', 28.00, 300, '某某制药'),
('MED003', '普拉洛芬滴眼液', '非甾体抗炎药', '5ml:5mg', '瓶', 35.00, 200, '某某制药'),
('MED004', '妥布霉素地塞米松眼膏', '复方制剂', '3.5g', '支', 18.00, 150, '某某制药'),
('MED005', '拉坦前列素滴眼液', '降眼压药', '2.5ml', '瓶', 98.00, 100, '某某制药'),
('MED006', '复方托吡卡胺滴眼液', '散瞳药', '5ml', '瓶', 15.00, 200, '某某制药'),
('MED007', '维生素A棕榈酸酯眼用凝胶', '维生素类', '5g', '支', 22.00, 180, '某某制药'),
('MED008', '氯霉素滴眼液', '抗生素类', '8ml:20mg', '瓶', 8.50, 400, '某某制药'),
('MED009', '贝美前列素滴眼液', '降眼压药', '3ml', '瓶', 120.00, 80, '某某制药'),
('MED010', '卡波姆眼用凝胶', '人工泪液', '10g', '支', 32.00, 250, '某某制药');

-- =============================================
-- 插入示例业务数据
-- =============================================

-- =============================================
-- 以下为业务数据，已注释掉，方便测试时从零开始
-- =============================================

-- -- 插入预约记录（患者的预约）
-- INSERT INTO appointment (appointment_no, patient_id, doctor_id, dept_id, appointment_date, appointment_time, symptom_desc, appointment_type, status, register_time, visit_time) VALUES
-- ('APT2024120300001', 9, 2, 1, '2024-12-05', '09:00-09:30', '眼睛干涩，视力模糊', 1, 2, '2024-12-03 10:00:00', '2024-12-05 09:15:00'),
-- ('APT2024120300002', 10, 3, 2, '2024-12-06', '10:00-10:30', '怀疑白内障，视力下降明显', 1, 1, '2024-12-03 11:00:00', NULL),
-- ('APT2024120300003', 11, 4, 4, '2024-12-07', '14:00-14:30', '糖尿病患者，需要检查眼底', 1, 1, '2024-12-03 14:00:00', NULL),
-- ('APT2024120300004', 12, 2, 1, '2024-12-08', '15:00-15:30', '眼睛红肿疼痛', 1, 1, '2024-12-03 15:00:00', NULL);

-- -- 插入病历记录（已就诊的患者）
-- INSERT INTO medical_record (appointment_id, patient_id, doctor_id, dept_id, chief_complaint, present_illness, physical_exam, diagnosis, treatment_plan, doctor_advice, visit_time) VALUES
-- (1, 9, 2, 1, '眼睛干涩，视力模糊', '患者诉近1个月来双眼干涩不适，视物模糊，尤其是长时间用眼后症状加重', '视力：右眼0.8，左眼0.9；眼压正常；裂隙灯检查：角膜透明，前房深度正常', '双眼干眼症', '1. 使用人工泪液滴眼液；2. 注意用眼卫生，避免长时间用眼；3. 一周后复查', '按时用药，注意休息', '2024-12-05 09:15:00');

-- -- 插入检查申请（医生开具的检查）
-- INSERT INTO exam_application (application_no, appointment_id, patient_id, doctor_id, exam_item_id, clinical_diagnosis, exam_purpose, status, payment_status) VALUES
-- ('EXA2024120500001', 1, 9, 2, 5, '双眼干眼症', '排除其他眼底病变', 1, 0);

-- -- 插入处方记录（医生开具的处方）
-- INSERT INTO prescription (prescription_no, appointment_id, patient_id, doctor_id, diagnosis, prescription_type, status, payment_status) VALUES
-- ('PRE2024120500001', 1, 9, 2, '双眼干眼症', 1, 0, 0);

-- -- 插入处方明细
-- INSERT INTO prescription_detail (prescription_id, medicine_id, quantity, dosage, unit_price, total_price) VALUES
-- (1, 2, 3, '每日4次，每次1滴', 28.00, 84.00),
-- (1, 7, 2, '每晚睡前使用', 22.00, 44.00);

-- -- 更新处方总金额
-- UPDATE prescription SET total_amount = 128.00 WHERE prescription_id = 1;

-- -- 插入缴费记录（已缴费的示例）
-- INSERT INTO payment_record (payment_no, patient_id, payment_type, related_id, amount, payment_method, payment_status, operator_id, payment_time) VALUES
-- ('PAY2024120500001', 9, 1, 1, 50.00, 3, 1, 9, '2024-12-05 09:00:00');

-- -- 插入药品入库记录
-- INSERT INTO medicine_stock_in (stock_in_no, medicine_id, quantity, unit_price, total_amount, supplier, batch_no, production_date, expiry_date, operator_id, stock_in_time, remark) VALUES
-- ('STK2024120100001', 1, 100, 10.00, 1000.00, '北京医药公司', 'BATCH20241201001', '2024-11-01', '2026-11-01', 1, '2024-12-01 10:00:00', '常规补货'),
-- ('STK2024120100002', 2, 50, 25.00, 1250.00, '北京医药公司', 'BATCH20241201002', '2024-11-01', '2026-11-01', 1, '2024-12-01 10:00:00', '常规补货'),
-- ('STK2024120100003', 5, 30, 90.00, 2700.00, '上海医药公司', 'BATCH20241201003', '2024-11-01', '2026-11-01', 1, '2024-12-01 11:00:00', '特殊药品补货');

-- =============================================
-- 创建测试账号说明
-- =============================================
/*
测试账号列表（所有账号密码统一为：123456）

1. 院长端：
   用户名：admin
   密码：123456
   角色：院长
   功能：员工管理、科室管理、患者管理、药品管理、收支管理

2. 医生端：
   用户名：doctor1 / doctor2 / doctor3
   密码：123456
   角色：医生
   功能：患者信息管理、检查项目开具、诊疗处方开具

3. 检查技师端：
   用户名：technician1 / technician2
   密码：123456
   角色：检查技师
   功能：项目检查管理（接收检查申请、录入检查数据、生成检查报告）

4. 前台端：
   用户名：reception1 / reception2
   密码：123456
   角色：前台
   功能：挂号分诊、收费结算、取药服务

5. 患者端：
   用户名：patient1 / patient2 / patient3 / patient4 / patient5
   密码：123456
   角色：患者
   功能：在线预约挂号、诊疗记录查询、在线缴费

注意：
- 所有密码在实际使用时需要通过后端加密后存储
- 示例数据仅供测试使用，生产环境请删除或修改
- 患者patient1（吴患者）已有完整的就诊流程数据，可用于测试各个功能模块
*/

-- 完成初始化
SELECT '数据库初始化完成！' AS message;
SELECT '已创建13个测试账号（1个院长、3个医生、2个技师、2个前台、5个患者）' AS info;
SELECT '所有账号密码统一为：123456' AS password_info;
