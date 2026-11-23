package ru.taskbase.task.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.taskbase.task.Task;

public interface TaskRepository extends JpaRepository<Task, Long> {
}
