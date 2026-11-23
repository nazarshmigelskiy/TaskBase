package ru.taskbase.theme;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.taskbase.theme.dto.NewThemeDto;
import ru.taskbase.theme.dto.ThemeDto;
import ru.taskbase.theme.service.ThemeService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/themes")
@Validated
public class ThemeController {
    private final ThemeService themeService;

    @GetMapping("/{id}")
    public ThemeDto getById(@PathVariable long id) {
        return themeService.getById(id);
    }

    @GetMapping
    public List<ThemeDto> getById(@RequestParam(defaultValue = "0") @PositiveOrZero int from,
                                  @RequestParam(defaultValue = "10") @Positive int size) {
        return themeService.getAll(from, size);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ThemeDto create(@Valid @RequestBody NewThemeDto dto) {
        return themeService.create(dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable long id) {
        themeService.delete(id);
    }
}
