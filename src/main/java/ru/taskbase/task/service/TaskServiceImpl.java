package ru.taskbase.task.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.taskbase.exception.NotFoundException;
import ru.taskbase.task.Task;
import ru.taskbase.task.TaskMapper;
import ru.taskbase.task.dto.NewTaskDto;
import ru.taskbase.task.dto.TaskDto;
import ru.taskbase.task.repository.TaskRepository;
import ru.taskbase.theme.Theme;
import ru.taskbase.theme.repository.ThemeRepository;
import ru.taskbase.util.OffsetPageRequest;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService{
    private final TaskRepository taskRepository;
    private final ThemeRepository themeRepository;

    @Override
    @Transactional
    public TaskDto create(NewTaskDto newTask) {
        Theme theme = themeRepository.findById(newTask.getTheme()).orElseThrow(
                () -> new NotFoundException("Тема не найдена")
        );

        Task task = TaskMapper.toTask(newTask);
        task.setTheme(theme);
        task.setCreatedOn(LocalDateTime.now());

        return TaskMapper.toDto(taskRepository.save(task));
    }

    @Override
    @Transactional(readOnly = true)
    public TaskDto getById(long id) {
        return TaskMapper.toDto(taskRepository.findById(id).orElseThrow(
                () -> new NotFoundException("Задание не найдено"))
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskDto> getAll(int from, int size) {
        OffsetPageRequest pageRequest = new OffsetPageRequest(from, size, Sort.by(
                Sort.Direction.DESC, "createdOn"));

        return taskRepository.findAll(pageRequest).stream()
                .map(TaskMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public void delete(long id) {
        Task task = taskRepository.findById(id).orElseThrow(
                () -> new NotFoundException("Задание не найдено")
        );

        taskRepository.delete(task);
    }
}
