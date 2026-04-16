INSERT INTO teacher_student (teacher_id, student_id)
SELECT teacher_user.id, student_user.id
FROM users teacher_user
CROSS JOIN users student_user
WHERE teacher_user.role = 'TEACHER'
  AND student_user.role = 'STUDENT'
  AND NOT EXISTS (SELECT 1 FROM teacher_student)
ORDER BY teacher_user.id, student_user.id
LIMIT 1;
