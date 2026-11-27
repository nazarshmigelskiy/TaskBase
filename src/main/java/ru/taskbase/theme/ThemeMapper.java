package ru.taskbase.theme;

import lombok.experimental.UtilityClass;
import ru.taskbase.theme.dto.NewThemeDto;
import ru.taskbase.theme.dto.ThemeDto;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@UtilityClass
public class ThemeMapper {
    private static final Pattern TASK_NUMBER_PATTERN =
            Pattern.compile("^\\s*(\\d+(?:\\.\\d+)*)\\.\\s+(.+)$");

    public Theme toTheme(NewThemeDto dto) {
        return parseName(dto.getName());
    }

    public ThemeDto toDto(Theme theme) {
        return new ThemeDto(
                theme.getId(),
                theme.getThemeNumber(),
                theme.getName());
    }

    public Theme parseName(String fullName) {
        String text = fullName.strip();
        Matcher matcher = TASK_NUMBER_PATTERN.matcher(text);

        if (matcher.matches()) {
            return new Theme(null, matcher.group(1), matcher.group(2));
        }

        return new Theme(null, null, text);
    }
}
