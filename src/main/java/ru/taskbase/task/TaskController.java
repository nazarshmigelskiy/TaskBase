package ru.taskbase.task;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.taskbase.task.dto.*;
import ru.taskbase.task.service.TaskService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/tasks")
@Validated
public class TaskController {
    private final TaskService taskService;

    @GetMapping
    public TaskPageDto getAllTasks(@RequestParam(defaultValue = "0") @PositiveOrZero int from,
                                   @RequestParam(defaultValue = "10") @Positive int size,
                                   @RequestParam(defaultValue = "") String q,
                                   @RequestParam(required = false) Long themeId,
                                   @RequestParam(required = false) @Positive Integer kimNumber,
                                   @RequestParam(required = false) String source,
                                   @RequestParam(required = false) Boolean favorite) {
        return taskService.getAll(from, size, q, themeId, kimNumber, source, favorite);
    }

    @GetMapping("/{id}")
    public TaskDto getById(@PathVariable long id) {
        return taskService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskDto create(@Valid @RequestBody NewTaskDto newTask) {
        return taskService.create(newTask);
    }

    @PatchMapping("/{id}/used")
    public TaskDto changeUsed(@PathVariable long id, @Valid @RequestBody UpdateTaskUsedDto dto) {
        return taskService.changeUsed(id, dto.used());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        taskService.delete(id);
    }

    @GetMapping("/sources")
    public List<String> getSources() {
        return taskService.getSources();
    }

    @GetMapping("/favorite")
    public TaskPageDto getFavorite(@RequestParam(defaultValue = "0") @PositiveOrZero int from,
                                   @RequestParam(defaultValue = "10") @Positive int size) {
        return taskService.getFavorite(from, size);
    }

    @PatchMapping("/{id}/favorite")
    public TaskDto changeFavorite(@PathVariable long id, @Valid @RequestBody UpdateTaskFavoriteDto dto) {
        return taskService.changeFavorite(id, dto.favorite());
    }
}
