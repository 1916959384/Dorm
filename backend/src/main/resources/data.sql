INSERT IGNORE INTO sys_user(id, username, password, role, phone, account_status) VALUES
(1, 'student1', '123456', 'STUDENT', '13800000001', 'ACTIVE'),
(2, 'manager1', '123456', 'DORM_MANAGER', '13800000002', 'ACTIVE'),
(3, 'repair1', '123456', 'REPAIRMAN', '13800000003', 'ACTIVE'),
(4, 'admin', '123456', 'ADMIN', '13800000004', 'ACTIVE'),
(5, 'repair2', '123456', 'REPAIRMAN', '13800000005', 'ACTIVE');

INSERT IGNORE INTO dormitory(id, building, room, capacity, manager_id) VALUES
(1, '1号楼', '101', 4, 2),
(2, '1号楼', '102', 4, 2),
(3, '2号楼', '201', 6, 2),
(4, '3号楼', '304', 6, 2);
