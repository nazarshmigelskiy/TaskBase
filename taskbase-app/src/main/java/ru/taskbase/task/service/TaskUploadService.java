package ru.taskbase.task.service;

import org.springframework.web.multipart.MultipartFile;
import ru.taskbase.task.dto.NewTaskDto;
import ru.taskbase.task.dto.TaskDto;
import ru.taskbase.task.dto.UpdateTaskDto;

import java.io.IOException;
import java.util.List;

public interface TaskUploadService {
    TaskDto create(NewTaskDto newTask, List<MultipartFile> images) throws IOException;

    TaskDto update(long id, UpdateTaskDto task, List<MultipartFile> images) throws IOException;
}
