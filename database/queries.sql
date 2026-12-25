-- Примерни заявки към базата.

-- 1. Разписанието на 11А с имена вместо номера.
SELECT l.day_of_week, l.start_time, l.end_time,
       s.name AS subject,
       t.first_name || ' ' || t.last_name AS teacher,
       r.name AS room
FROM lessons l
JOIN classes c ON c.id = l.class_id
JOIN subjects s ON s.id = l.subject_id
JOIN teachers t ON t.id = l.teacher_id
JOIN rooms r ON r.id = l.room_id
WHERE c.name = '11А'
ORDER BY l.day_of_week, l.start_time;

-- 2. Колко ученици има във всеки клас, включително в празните.
SELECT c.name, count(st.id) AS students
FROM classes c
LEFT JOIN students st ON st.class_id = c.id
GROUP BY c.id, c.name
ORDER BY c.name;

-- 3. Учители с повече от 4 часа седмично.
SELECT t.first_name, t.last_name, count(*) AS lessons
FROM lessons l
JOIN teachers t ON t.id = l.teacher_id
GROUP BY t.id, t.first_name, t.last_name
HAVING count(*) > 4
ORDER BY lessons DESC;

-- 4. Свободни кабинети в понеделник между 09:40 и 10:20.
SELECT r.name
FROM rooms r
WHERE NOT EXISTS (
    SELECT 1
    FROM lessons l
    WHERE l.room_id = r.id
      AND l.day_of_week = 1
      AND l.start_time < '10:20'
      AND l.end_time > '09:40'
)
ORDER BY r.name;
