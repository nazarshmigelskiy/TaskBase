package ru.taskbase.task.service;

import ru.taskbase.task.dto.NewTaskDto;
import ru.taskbase.task.dto.TaskDto;
import ru.taskbase.task.dto.TaskPageDto;

import java.util.List;

public interface TaskService {
    TaskDto create(NewTaskDto newTask);

    TaskDto getById(long id);

    TaskPageDto getAll(int from, int size, String q, Long taskId, Integer kimNumber, String source, Boolean favorite);

    TaskPageDto getFavorite(int from, int size);

    void delete(long id);

    int backfillKimRanges();

    List<String> getSources();

    TaskDto changeUsed(long id, Boolean used);

    TaskDto changeFavorite(long id, Boolean favorite);
}
