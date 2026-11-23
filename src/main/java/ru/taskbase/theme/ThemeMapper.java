package ru.taskbase.theme;

import lombok.experimental.UtilityClass;
import ru.taskbase.theme.dto.NewThemeDto;
import ru.taskbase.theme.dto.ThemeDto;

@UtilityClass
public class ThemeMapper {
    public Theme toTheme(NewThemeDto dto) {
        return new Theme(null,
                dto.getName());
    }

    public ThemeDto toDto(Theme theme) {
        return new ThemeDto(
                theme.getId(),
                theme.getName());
    }
}
