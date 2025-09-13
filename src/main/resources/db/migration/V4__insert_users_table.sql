INSERT INTO users (id, name, password, email, role) VALUES
(1, 'Anna', '$2a$10$znPddDi0OFZH7q2JV6DZ7.6ZzZjMH37A1.aBtkaYR3Ibf0OOcFrEW', 'anna@mail.com', 'TASK_CREATOR'),
(2, 'Denis', '$2a$10$znPddDi0OFZH7q2JV6DZ7.6ZzZjMH37A1.aBtkaYR3Ibf0OOcFrEW', 'den@mail.com', 'TASK_CREATOR'),
(3, 'Clara', '$2a$10$znPddDi0OFZH7q2JV6DZ7.6ZzZjMH37A1.aBtkaYR3Ibf0OOcFrEW', 'clara@mail.com', 'TASK_EXECUTOR'),
(4, 'Bob', '$2a$10$znPddDi0OFZH7q2JV6DZ7.6ZzZjMH37A1.aBtkaYR3Ibf0OOcFrEW', 'bob@mail.com', 'TASK_EXECUTOR'),
(5, 'Inna', '$2a$10$znPddDi0OFZH7q2JV6DZ7.6ZzZjMH37A1.aBtkaYR3Ibf0OOcFrEW', 'inna@mail.com', 'TASK_EXECUTOR');

SELECT setval('user_id_seq', (SELECT MAX(id) from USERS));
