package ru.taskbase.theme.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.taskbase.exception.NotFoundException;
import ru.taskbase.theme.Theme;
import ru.taskbase.theme.ThemeMapper;
import ru.taskbase.theme.dto.NewThemeDto;
import ru.taskbase.theme.dto.ThemeDto;
import ru.taskbase.theme.repository.ThemeRepository;
import ru.taskbase.util.OffsetPageRequest;

import java.math.BigInteger;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ThemeServiceImpl implements ThemeService {
    private final ThemeRepository themeRepository;

    @Override
    @Transactional
    public ThemeDto create(NewThemeDto dto) {
        Theme theme = ThemeMapper.toTheme(dto);
        return ThemeMapper.toDto(themeRepository.save(theme));
    }

    @Override
    @Transactional(readOnly = true)
    public ThemeDto getById(Long id) {
        return ThemeMapper.toDto(themeRepository.findById(id).orElseThrow(
                        () -> new NotFoundException("Тема не найдена")
                )
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<ThemeDto> getAll(int from, int size) {
        Comparator<Theme> order = Comparator.comparing(
                        Theme::getThemeNumber,
                        Comparator.nullsLast(ThemeServiceImpl::compareThemeNumbers)
                ).thenComparing(Theme::getName)
                .thenComparing(Theme::getId);

        return themeRepository.findAll().stream()
                .sorted(order)
                .skip(from)
                .limit(size)
                .map(ThemeMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public void delete(long id) {
        Theme theme = themeRepository.findById(id).orElseThrow(
                () -> new NotFoundException("Тема не найдена")
        );

        themeRepository.delete(theme);
    }

    private static int compareThemeNumbers(String left, String right) {
        String[] leftParts = left.split("\\.");
        String[] rightParts = right.split("\\.");
        int commonLength = Math.min(leftParts.length, rightParts.length);

        for (int i = 0; i < commonLength; i++) {
            int order = new BigInteger(leftParts[i])
                    .compareTo(new BigInteger(rightParts[i]));

            if (order != 0) {
                return order;
            }
        }

        return Integer.compare(leftParts.length, rightParts.length);
    }
}
