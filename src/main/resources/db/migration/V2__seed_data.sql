INSERT INTO departments (name, code) VALUES ('Engineering', 'ENG');
INSERT INTO departments (name, code) VALUES ('Human Resources', 'HR');
INSERT INTO departments (name, code) VALUES ('Finance', 'FIN');
INSERT INTO departments (name, code) VALUES ('Operations', 'OPS');

INSERT INTO employees (emp_code, first_name, last_name, email, phone, job_title, salary, status, department_id)
VALUES ('EMP-1001', 'Aarav', 'Patel', 'aarav.patel@company.com', '+91-9876543210', 'Senior Backend Engineer', 1450000, 'ACTIVE', 1);

INSERT INTO employees (emp_code, first_name, last_name, email, phone, job_title, salary, status, department_id)
VALUES ('EMP-1002', 'Meera', 'Shah', 'meera.shah@company.com', '+91-9876543211', 'HR Manager', 980000, 'ACTIVE', 2);

INSERT INTO employees (emp_code, first_name, last_name, email, phone, job_title, salary, status, department_id)
VALUES ('EMP-1003', 'Rohan', 'Desai', 'rohan.desai@company.com', '+91-9876543212', 'Financial Analyst', 1120000, 'ON_LEAVE', 3);
