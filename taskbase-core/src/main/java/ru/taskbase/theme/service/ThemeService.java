package ru.taskbase.theme.service;

import ru.taskbase.theme.dto.NewThemeDto;
import ru.taskbase.theme.dto.ThemeDto;

import java.util.List;

public interface ThemeService {
    ThemeDto create(NewThemeDto dto);

    ThemeDto getById(Long id);

    List<ThemeDto> getAll(int from, int size);

    void delete(long id);
}
