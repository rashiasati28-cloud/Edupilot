package com.edupilot.repository;
import com.edupilot.entity.Task; import org.springframework.data.jpa.repository.EntityGraph; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List; import java.util.Optional;
public interface TaskRepository extends JpaRepository<Task, Long>{
  @EntityGraph(attributePaths = {"assignedTo","createdBy"})
  List<Task> findByAssignedToId(Long userId);

  @EntityGraph(attributePaths = {"assignedTo","createdBy"})
  List<Task> findByCreatedById(Long userId);

  @Override
  @EntityGraph(attributePaths = {"assignedTo","createdBy"})
  Optional<Task> findById(Long id);
}
