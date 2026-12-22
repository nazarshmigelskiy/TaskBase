package ru.taskbase.task;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.taskbase.task.dto.*;
import ru.taskbase.task.service.TaskService;
import ru.taskbase.task.service.TaskUploadService;

import java.io.IOException;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/tasks")
@Validated
public class TaskController {
    private final TaskService taskService;
    private final TaskUploadService taskUploadService;

    @GetMapping
    public TaskPageDto getAllTasks(@RequestParam(defaultValue = "0") @PositiveOrZero int from,
                                   @RequestParam(defaultValue = "10") @Positive int size,
                                   @RequestParam(defaultValue = "") String q,
                                   @RequestParam(required = false) Long themeId,
                                   @RequestParam(required = false) @Positive Integer kimNumber,
                                   @RequestParam(defaultValue = "") String source,
                                   @RequestParam(required = false) Boolean favorite,
                                   @RequestParam(required = false) Boolean used) {
        return taskService.getAll(from, size, q, themeId, kimNumber, source, favorite, used);
    }

    @GetMapping("/{id}")
    public TaskDto getById(@PathVariable long id) {
        return taskService.getById(id);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public TaskDto create(@Valid @RequestBody NewTaskDto newTask) {
        return taskService.create(newTask);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public TaskDto createWithImages(
            @Valid @RequestPart("task") NewTaskDto task,
            @RequestPart(value = "images", required = false) List<MultipartFile> images
    ) throws IOException {
        return taskUploadService.create(task, images == null ? List.of() : images);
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

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public TaskDto updateTask(@PathVariable long id, @Valid @RequestBody UpdateTaskDto dto) {
        return taskService.update(id, dto);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public TaskDto updateWithImages(
            @PathVariable long id,
            @Valid @RequestPart("task") UpdateTaskDto dto,
            @RequestPart(value = "images", required = false) List<MultipartFile> images) throws IOException {
        return taskUploadService.update(id, dto, images == null ? List.of() : images);
    }
}
