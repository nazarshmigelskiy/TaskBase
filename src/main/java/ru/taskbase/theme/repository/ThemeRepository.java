package ru.taskbase.theme.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.taskbase.theme.Theme;

import java.util.Optional;

public interface ThemeRepository extends JpaRepository<Theme, Long> {
    Optional<Theme> findByName(String name);
}
