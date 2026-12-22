package ru.taskbase.task.importer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.taskbase.exception.BadRequestException;
import ru.taskbase.exception.NotFoundException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExcelImageResolverTest {
    @TempDir Path folder;

    private List<Path> resolve(String link, int count) {
        var row = new ExcelTaskRow(7, "Русь", "9", "Вопрос", null, null, null, link, count);
        return ExcelImageResolver.resolve(folder.resolve("tasks.xlsx"), row);
    }

    @Test
    void skipsRowsWithoutImages() {
        assertTrue(resolve(null, 0).isEmpty());
    }

    @Test
    void keepsNumberedImagesInOrder() throws IOException {
        Path maps = Files.createDirectory(folder.resolve("Карты"));
        Path first = Files.createFile(maps.resolve("карта.1_1.png"));
        Path second = Files.createFile(maps.resolve("карта.1_2.png"));
        assertEquals(List.of(first, second), resolve("Карты/карта.1_1.png", 2));
    }

    @Test
    void reportsMissingSecondImage() throws IOException {
        Files.createFile(folder.resolve("map_1.jpg"));
        var error = assertThrows(NotFoundException.class, () -> resolve("map_1.jpg", 2));
        assertTrue(error.getMessage().contains("map_2.jpg"));
    }

    @Test
    void requiresNumberingOnlyForMultipleImages() throws IOException {
        Path image = Files.createFile(folder.resolve("map.jpg"));
        assertEquals(List.of(image), resolve("map.jpg", 1));
        assertThrows(BadRequestException.class, () -> resolve("map.jpg", 2));
    }

    @Test
    void rejectsAbsoluteAndEscapingPaths() {
        assertThrows(BadRequestException.class, () -> resolve(folder.resolve("map.jpg").toString(), 1));
        assertThrows(BadRequestException.class, () -> resolve("maps/../../map.jpg", 1));
    }
}
