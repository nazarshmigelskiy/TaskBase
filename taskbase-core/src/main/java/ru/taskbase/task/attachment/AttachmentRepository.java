package ru.taskbase.task.attachment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface AttachmentRepository extends JpaRepository<TaskAttachment, Long> {

    @Query("select a.relativePath from TaskAttachment a where a.task.id = :taskId")
    List<String> findRelativePathsByTaskId(@Param("taskId") Long taskId);

    List<TaskAttachment> findAllByTaskIdOrderBySortOrderAsc(Long taskId);

    List<TaskAttachment> findAllByTaskIdInOrderBySortOrderAsc(Collection<Long> taskIds);

}
