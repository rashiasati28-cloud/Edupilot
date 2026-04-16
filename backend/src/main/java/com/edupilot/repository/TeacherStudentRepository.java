package com.edupilot.repository;

import com.edupilot.entity.TeacherStudent;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeacherStudentRepository extends JpaRepository<TeacherStudent, Long> {
  @EntityGraph(attributePaths = {"teacher", "student"})
  List<TeacherStudent> findByTeacherId(Long teacherId);

  @EntityGraph(attributePaths = {"teacher", "student"})
  List<TeacherStudent> findByStudentId(Long studentId);

  Optional<TeacherStudent> findByTeacherIdAndStudentId(Long teacherId, Long studentId);
}
