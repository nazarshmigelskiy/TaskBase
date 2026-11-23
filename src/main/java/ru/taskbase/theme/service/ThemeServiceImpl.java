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

import java.util.List;

@Service
@RequiredArgsConstructor
public class ThemeServiceImpl implements ThemeService {
    private final ThemeRepository themeRepository;

    @Override
    @Transactional
    public ThemeDto create(NewThemeDto dto) {
        return ThemeMapper.toDto(themeRepository.save(new Theme(null, dto.getName())));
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
        OffsetPageRequest pageRequest = new OffsetPageRequest(
                from, size, Sort.by(Sort.Direction.ASC, "name"));

        return themeRepository.findAll(pageRequest).stream()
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
}
