-- Employee user
INSERT INTO employee (empl_id, first_name, last_name, role, leave_days_available, password_hash)
VALUES ('123456', 'Ethan', 'Evans', 'EMPLOYEE', 20, '$2a$10$Dow1Ah0eGYE7dcveN0pTcOdXe3U44y7NULmKMluSleqU9jw.CyS/u');

-- Manager user
INSERT INTO employee (empl_id, first_name, last_name, role, leave_days_available, password_hash)
VALUES ('654321', 'Melokuhle', 'Ntshonga', 'MANAGER', 30, '$2a$10$Dow1Ah0eGYE7dcveN0pTcOdXe3U44y7NULmKMluSleqU9jw.CyS/u');
