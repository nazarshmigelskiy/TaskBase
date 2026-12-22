package ru.taskbase.task.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.taskbase.exception.NotFoundException;
import ru.taskbase.task.Task;
import ru.taskbase.task.attachment.AttachmentRepository;
import ru.taskbase.task.dto.NewTaskDto;
import ru.taskbase.task.dto.UpdateTaskDto;
import ru.taskbase.task.repository.TaskRepository;
import ru.taskbase.theme.Theme;
import ru.taskbase.theme.repository.ThemeRepository;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {
    @Mock TaskRepository tasks;
    @Mock ThemeRepository themes;
    @Mock AttachmentRepository attachments;
    @InjectMocks TaskServiceImpl service;

    @Test
    void rejectsMissingThemeBeforeSavingAnything() {
        NewTaskDto input = new NewTaskDto("Условие", "9", null, 42L, false, null, null);
        when(themes.findById(42L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.create(input));
        verifyNoInteractions(tasks, attachments);
    }

    @Test
    void textEditRecalculatesKimAndPreservesFlagsDateAndImages() {
        Task task = new Task();
        task.setId(7L);
        task.setUsed(true);
        task.setFavorite(true);
        LocalDateTime created = LocalDateTime.of(2025, 1, 1, 12, 0);
        task.setCreatedOn(created);
        Theme theme = new Theme(3L, "2", "Русь");
        when(tasks.findForUpdate(7L)).thenReturn(Optional.of(task));
        when(themes.findById(3L)).thenReturn(Optional.of(theme));

        service.update(7L, new UpdateTaskDto("Вопрос", "9–12", 3L, "ФИПИ", 2025, "Ответ"));

        assertEquals(9, task.getKimFrom());
        assertEquals(12, task.getKimTo());
        assertSame(theme, task.getTheme());
        assertEquals(created, task.getCreatedOn());
        assertTrue(task.isUsed());
        assertTrue(task.getFavorite());
        verifyNoInteractions(attachments);
    }
}
