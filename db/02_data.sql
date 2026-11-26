--
-- PostgreSQL database dump
--

\restrict 8LI5qv3CbqDra5czO3CnDattwaNbPxgilqWWeKwSbbJwiOh9J7gXaf8TXP3V0yI

-- Dumped from database version 17.11
-- Dumped by pg_dump version 17.11

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Data for Name: users; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.users (id, username, password, email, enabled) VALUES (1, 'admin', '$2a$10$kLHOa8u7y05bh51uRlO46O/kC0B8LypeE9p6/M6NFylN16WPkj8PW', 'admin@google.com', true);
INSERT INTO public.users (id, username, password, email, enabled) VALUES (3, 'student1', '$2a$10$nIEwOoRaWRoGxX2FcfWq3OCGvzI38Hlj6V8sx34LiKPIqznt5hOgy', 'ivani@gmail.com', true);
INSERT INTO public.users (id, username, password, email, enabled) VALUES (5, 'student2', '$2a$10$xS/rarQiS4dB7Q7wUkF35O06HG1BCevJXuHTEqSXVb2Oy72FimI.S', 'rogachova@gmail.com', true);
INSERT INTO public.users (id, username, password, email, enabled) VALUES (6, 'teacher1', '$2b$10$mpKaBnm9PVI06TAXZfMAVOgNjBxJozJHm7mCxtcFGdKEh5e.SVD12', 'teacher1@example.com', true);
INSERT INTO public.users (id, username, password, email, enabled) VALUES (7, 'teacher2', '$2a$10$dYdNaCOvfNKcQmXRZlYVXOhBnFZuyuKILZ3odt63jOiU9TblO7iwG', 'vladislayv@gmail.com', true);


--
-- Data for Name: teachers; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.teachers (id, first_name, last_name, subject, user_id) VALUES (2, 'Алина', 'Рокстарович', 'Коррупция и ее общественная опасность', NULL);
INSERT INTO public.teachers (id, first_name, last_name, subject, user_id) VALUES (3, 'Мария', 'Черемша', 'Безопасность жизнедеятельности человека', NULL);
INSERT INTO public.teachers (id, first_name, last_name, subject, user_id) VALUES (1, 'Илья', 'Волков', 'Математика', 6);


--
-- Data for Name: courses; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.courses (id, title, teacher_id, description, theme, enroll_until) VALUES (1, 'БЖЧ', 3, 'Научим Вас действовать в опасных ситуациях для жизни, а также как их избежать', NULL, NULL);
INSERT INTO public.courses (id, title, teacher_id, description, theme, enroll_until) VALUES (2, 'Математический Анализ', 1, 'Научим Вас основам математического анализа, нахождению интеграла и тд', 'Высшая математика', NULL);
INSERT INTO public.courses (id, title, teacher_id, description, theme, enroll_until) VALUES (3, 'Аналитическая геометрия и линейная алгебра', 1, 'На данном курсе мы изучим векторы, матрицы и системы линейных уравнений', 'Высшая математика', NULL);


--
-- Data for Name: students; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.students (id, first_name, last_name, email, user_id) VALUES (4, 'Анастасия', 'Попова', 'anastP@example.com', NULL);
INSERT INTO public.students (id, first_name, last_name, email, user_id) VALUES (5, 'Иван', 'Иванов', 'ivani@gmail.com', 3);
INSERT INTO public.students (id, first_name, last_name, email, user_id) VALUES (6, 'Дарья', 'Рогачёва', 'rogachova@gmail.com', 5);
INSERT INTO public.students (id, first_name, last_name, email, user_id) VALUES (7, 'Владислав', 'Воробей', 'vladislayv@gmail.com', 7);


--
-- Data for Name: enrollments; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.enrollments (id, student_id, course_id, enroll_date, status) VALUES (2, 4, 2, '2026-10-30', 'active');
INSERT INTO public.enrollments (id, student_id, course_id, enroll_date, status) VALUES (4, 5, 2, '2026-11-08', 'active');


--
-- Data for Name: grades; Type: TABLE DATA; Schema: public; Owner: -
--



--
-- Data for Name: roles; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.roles (id, name) VALUES (1, 'ROLE_ADMIN');
INSERT INTO public.roles (id, name) VALUES (2, 'ROLE_USER');
INSERT INTO public.roles (id, name) VALUES (3, 'ROLE_TEACHER');


--
-- Data for Name: user_roles; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.user_roles (user_id, role_id) VALUES (1, 1);
INSERT INTO public.user_roles (user_id, role_id) VALUES (3, 2);
INSERT INTO public.user_roles (user_id, role_id) VALUES (5, 2);
INSERT INTO public.user_roles (user_id, role_id) VALUES (6, 3);
INSERT INTO public.user_roles (user_id, role_id) VALUES (7, 2);


--
-- Name: courses_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.courses_id_seq', 5, true);


--
-- Name: enrollments_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.enrollments_id_seq', 6, true);


--
-- Name: grades_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.grades_id_seq', 1, false);


--
-- Name: roles_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.roles_id_seq', 3, true);


--
-- Name: students_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.students_id_seq', 9, true);


--
-- Name: teachers_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.teachers_id_seq', 3, true);


--
-- Name: users_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.users_id_seq', 9, true);


--
-- PostgreSQL database dump complete
--

\unrestrict 8LI5qv3CbqDra5czO3CnDattwaNbPxgilqWWeKwSbbJwiOh9J7gXaf8TXP3V0yI

