package ru.taskbase.task.service;

import ru.taskbase.task.attachment.PreparedAttachment;
import ru.taskbase.task.dto.NewTaskDto;
import ru.taskbase.task.dto.TaskDto;
import ru.taskbase.task.dto.TaskPageDto;
import ru.taskbase.task.dto.UpdateTaskDto;

import java.util.List;

public interface TaskService {
    TaskDto create(NewTaskDto newTask);

    TaskDto create(NewTaskDto newTask, List<PreparedAttachment> images);

    TaskDto getById(long id);

    TaskPageDto getAll(int from, int size, String q, Long taskId,
                       Integer kimNumber, String source, Boolean favorite, Boolean used);

    TaskPageDto getFavorite(int from, int size);

    void delete(long id);


    List<String> getSources();

    TaskDto changeUsed(long id, Boolean used);

    TaskDto changeFavorite(long id, Boolean favorite);

    TaskDto update(long id, UpdateTaskDto dto);

    TaskDto update(long id, UpdateTaskDto dto, List<PreparedAttachment> images);
}
