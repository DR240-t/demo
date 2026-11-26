-- =====================================================================
-- Приведение БД facultative_db к тому, что ожидает проект.
-- Можно запускать повторно: всё написано через IF NOT EXISTS / ON CONFLICT.
-- Выполнить в pgAdmin: Query Tool -> вставить весь файл -> F5.
-- =====================================================================

-- 1. Роль преподавателя
INSERT INTO roles (name) VALUES ('ROLE_TEACHER') ON CONFLICT (name) DO NOTHING;

-- 2. Новые колонки (без них страницы «Каталог», «Мои курсы», «Преподаватели», «Записи» дают ошибку 500)
ALTER TABLE courses  ADD COLUMN IF NOT EXISTS enroll_until DATE;   -- до какой даты открыта запись (NULL = без ограничения)
ALTER TABLE teachers ADD COLUMN IF NOT EXISTS user_id BIGINT UNIQUE REFERENCES users(id) ON DELETE SET NULL;

-- 3. Одна оценка на одну запись, оценка от 1 до 10
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'grades_enrollment_unique') THEN
        ALTER TABLE grades ADD CONSTRAINT grades_enrollment_unique UNIQUE (enrollment_id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'grades_range') THEN
        ALTER TABLE grades ADD CONSTRAINT grades_range CHECK (grade BETWEEN 1 AND 10);
    END IF;
END $$;

-- 4. Аккаунт преподавателя для проверки: логин teacher1, пароль Admin123!
--    (привязан к преподавателю с id = 1, это Илья Волков, у него курсы 2 и 3)
--    Если он не нужен, этот блок можно не выполнять.
INSERT INTO users (username, password, email, enabled)
VALUES ('teacher1', '$2b$10$mpKaBnm9PVI06TAXZfMAVOgNjBxJozJHm7mCxtcFGdKEh5e.SVD12', 'teacher1@example.com', TRUE)
ON CONFLICT (username) DO NOTHING;

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.username = 'teacher1' AND r.name = 'ROLE_TEACHER'
ON CONFLICT DO NOTHING;

UPDATE teachers
SET user_id = (SELECT id FROM users WHERE username = 'teacher1')
WHERE id = 1 AND user_id IS NULL;
