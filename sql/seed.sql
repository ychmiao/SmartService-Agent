-- 初始化演示用户及其课程订单，方便对照不同用户的数据范围。
USE smartservice;
-- 演示密码均为 password（BCrypt）；仅用于本地演示，生产必须更换并启用 HTTPS。
INSERT INTO app_user(username,password_hash,role) VALUES
('alice','$2a$10$hDo0yXHBs.x1UQoemkrjJuodzUcAlD0L2EPwjxv3sV/nlxKtulyeS','USER'),
('bob','$2a$10$hDo0yXHBs.x1UQoemkrjJuodzUcAlD0L2EPwjxv3sV/nlxKtulyeS','USER'),
('admin','$2a$10$hDo0yXHBs.x1UQoemkrjJuodzUcAlD0L2EPwjxv3sV/nlxKtulyeS','ADMIN')
ON DUPLICATE KEY UPDATE username=VALUES(username);
INSERT INTO course_order(order_no,user_id,course_name,amount,status,created_at) SELECT x.no,u.id,x.course,x.amount,x.status,x.created FROM app_user u JOIN (
 SELECT 'ORD20260001' no,'alice' username,'Java 后端工程师就业班' course,2999.00 amount,'PAID' status,'2026-09-01 10:00:00' created UNION ALL
 SELECT 'ORD20260002','alice','Spring AI Agent 实战课',1599.00,'PAID','2026-09-10 11:00:00' UNION ALL
 SELECT 'ORD20260003','alice','MySQL 性能优化',899.00,'PAID','2026-08-15 09:00:00' UNION ALL
 SELECT 'ORD20260004','alice','Redis 高并发专题',699.00,'REFUNDED','2026-07-12 14:00:00' UNION ALL
 SELECT 'ORD20260005','alice','前端基础入门',499.00,'PAID','2026-10-01 12:00:00' UNION ALL
 SELECT 'ORD20260006','alice','算法秋招冲刺',1299.00,'PAID','2026-10-03 16:00:00' UNION ALL
 SELECT 'ORD20260007','bob','Python 数据分析',1299.00,'PAID','2026-09-02 10:00:00' UNION ALL
 SELECT 'ORD20260008','bob','Django 企业项目',1899.00,'PAID','2026-09-11 11:00:00' UNION ALL
 SELECT 'ORD20260009','bob','Vue 3 工程化',999.00,'PAID','2026-08-18 09:00:00' UNION ALL
 SELECT 'ORD20260010','bob','Linux 云原生基础',799.00,'PAID','2026-07-22 14:00:00' UNION ALL
 SELECT 'ORD20260011','bob','Docker 与 Kubernetes',1699.00,'PAID','2026-10-06 12:00:00' UNION ALL
 SELECT 'ORD20260012','bob','计算机网络面试课',599.00,'CANCELLED','2026-10-08 16:00:00'
) x ON u.username=x.username
ON DUPLICATE KEY UPDATE course_name=VALUES(course_name),amount=VALUES(amount),status=VALUES(status);
