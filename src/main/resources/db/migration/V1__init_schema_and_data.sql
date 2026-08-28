-- Flyway Migration V1: Create tables and seed data
-- Enable pgvector extension
CREATE EXTENSION IF NOT EXISTS vector;

-- Department table
CREATE TABLE IF NOT EXISTS department (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    description TEXT
);

-- Employee table
CREATE TABLE IF NOT EXISTS employee (
    id              BIGSERIAL PRIMARY KEY,
    employee_code   VARCHAR(50) UNIQUE NOT NULL,
    full_name       VARCHAR(255) NOT NULL,
    email           VARCHAR(255),
    phone           VARCHAR(30),
    department_id   BIGINT REFERENCES department (id),
    position        VARCHAR(100),
    salary          DECIMAL(15, 2),
    status          VARCHAR(30) DEFAULT 'ACTIVE'
);

-- Leave request table
CREATE TABLE IF NOT EXISTS leave_request (
    id          BIGSERIAL PRIMARY KEY,
    employee_id BIGINT REFERENCES employee (id),
    start_date  DATE NOT NULL,
    end_date    DATE NOT NULL,
    reason      TEXT,
    status      VARCHAR(30) DEFAULT 'PENDING'
);

-- Internal document metadata table
CREATE TABLE IF NOT EXISTS internal_document (
    id          BIGSERIAL PRIMARY KEY,
    file_name   VARCHAR(500) NOT NULL,
    file_type   VARCHAR(50),
    file_size   BIGINT,
    description TEXT,
    uploaded_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    status      VARCHAR(30) DEFAULT 'ACTIVE'
);

-- =====================
-- SEED DATA
-- =====================

-- Departments
INSERT INTO department (name, description) VALUES
    ('IT', 'Information Technology Department - phát triển phần mềm và hạ tầng công nghệ'),
    ('HR', 'Human Resources Department - quản lý nhân sự và tuyển dụng'),
    ('Marketing', 'Marketing Department - tiếp thị và phát triển thương hiệu'),
    ('Accounting', 'Accounting Department - kế toán và tài chính'),
    ('Sales', 'Sales Department - kinh doanh và bán hàng');

-- Employees
INSERT INTO employee (employee_code, full_name, email, phone, department_id, position, salary, status) VALUES
    ('RKS001', 'Nguyễn Văn An',   'an.nguyen@rikkeisoft.com',   '0901234567', 1, 'Senior Software Engineer', 25000000, 'ACTIVE'),
    ('RKS002', 'Trần Thị Bình',   'binh.tran@rikkeisoft.com',   '0912345678', 2, 'HR Manager',               20000000, 'ACTIVE'),
    ('RKS003', 'Lê Minh Cường',   'cuong.le@rikkeisoft.com',    '0923456789', 1, 'Junior Developer',         15000000, 'ACTIVE'),
    ('RKS004', 'Phạm Thị Dung',   'dung.pham@rikkeisoft.com',   '0934567890', 3, 'Marketing Specialist',     18000000, 'ACTIVE'),
    ('RKS005', 'Hoàng Văn Em',    'em.hoang@rikkeisoft.com',    '0945678901', 4, 'Accountant',               16000000, 'ACTIVE'),
    ('RKS006', 'Vũ Thị Fương',    'fuong.vu@rikkeisoft.com',    '0956789012', 1, 'Tech Lead',                30000000, 'ACTIVE'),
    ('RKS007', 'Đặng Văn Giang',  'giang.dang@rikkeisoft.com',  '0967890123', 5, 'Sales Manager',            22000000, 'ACTIVE'),
    ('RKS008', 'Bùi Thị Hoa',     'hoa.bui@rikkeisoft.com',     '0978901234', 2, 'HR Specialist',            17000000, 'ACTIVE'),
    ('RKS009', 'Ngô Minh Hiếu',   'hieu.ngo@rikkeisoft.com',    '0989012345', 1, 'DevOps Engineer',          26000000, 'ACTIVE'),
    ('RKS010', 'Trịnh Thị Lan',   'lan.trinh@rikkeisoft.com',   '0990123456', 3, 'Content Creator',          14000000, 'ACTIVE');

-- Leave requests
INSERT INTO leave_request (employee_id, start_date, end_date, reason, status) VALUES
    (1, '2026-01-15', '2026-01-17', 'Nghỉ phép cá nhân',          'APPROVED'),
    (1, '2026-03-20', '2026-03-21', 'Khám sức khỏe định kỳ',      'APPROVED'),
    (1, '2026-06-10', '2026-06-12', 'Việc gia đình',               'APPROVED'),
    (2, '2026-02-05', '2026-02-06', 'Nghỉ phép thường niên',       'APPROVED'),
    (2, '2026-05-01', '2026-05-03', 'Du lịch gia đình',            'APPROVED'),
    (3, '2026-04-08', '2026-04-09', 'Ốm đau',                      'APPROVED'),
    (4, '2026-03-15', '2026-03-16', 'Việc riêng',                  'APPROVED'),
    (5, '2026-07-20', '2026-07-22', 'Nghỉ mát cùng công ty',       'PENDING'),
    (6, '2026-08-05', '2026-08-05', 'Khám sức khỏe',               'PENDING'),
    (1, '2026-09-10', '2026-09-11', 'Nghỉ phép tích lũy',          'PENDING');
