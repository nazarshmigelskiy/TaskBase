package ru.taskbase.task.service;

import ru.taskbase.task.dto.NewTaskDto;
import ru.taskbase.task.dto.TaskDto;

import java.util.List;

public interface TaskService {
    TaskDto create(NewTaskDto newTask);

    TaskDto getById(long id);

    List<TaskDto> getAll(int from, int size);

    void delete(long id);
}
