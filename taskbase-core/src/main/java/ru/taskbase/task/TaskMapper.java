package ru.taskbase.task;

import lombok.experimental.UtilityClass;
import ru.taskbase.task.dto.NewTaskDto;
import ru.taskbase.task.dto.TaskDto;

@UtilityClass
public class TaskMapper {
    public Task toTask(NewTaskDto newTask) {
        KimRange range = KimRange.parse(newTask.getTaskNumber());
        return new Task(
                null,
                newTask.getDescription(),
                newTask.getTaskNumber(),
                newTask.getSource(),
                null,
                newTask.isUsed(),
                newTask.getSourceYear(),
                newTask.getAnswer(),
                null,
                range.from(),
                range.to(),
                false
        );
    }

    public TaskDto toDto(Task task) {
        return new TaskDto(
                task.getId(),
                task.getDescription(),
                task.getTaskNumber(),
                task.getSource(),
                task.getTheme().getName(),
                task.isUsed(),
                task.getSourceYear(),
                task.getAnswer(),
                task.getCreatedOn(),
                task.getFavorite(),
                task.getTheme().getId()
        );
    }
}
