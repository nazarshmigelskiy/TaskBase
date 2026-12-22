package ru.taskbase.task.importer;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ru.taskbase.exception.BadRequestException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

class ExcelTaskReaderTest {
    @TempDir Path directory;
    private final ExcelTaskReader reader = new ExcelTaskReader();

    private Path workbook(Consumer<Row> customize) throws IOException {
        Path file = directory.resolve("Задания.xlsx");
        try (var book = new XSSFWorkbook(); var output = Files.newOutputStream(file)) {
            var sheet = book.createSheet();
            sheet.createRow(0).createCell(1).setCellValue("Тема");
            sheet.createRow(1);
            Row row = sheet.createRow(3);
            row.createCell(1).setCellValue("2. Русь");
            row.createCell(2).setCellValue(9);
            row.createCell(3).setCellValue("Вопрос\n1) Событие");
            customize.accept(row);
            book.write(output);
        }
        return file;
    }

    @Test
    void readsBothFileAndStreamPreservingRealRowNumber() throws IOException {
        Path file = workbook(row -> {
            row.createCell(4).setCellFormula("HYPERLINK(\"map_1.jpg\",\"Карты (2 файла)\")");
            row.createCell(5).setCellValue("123");
            row.createCell(6).setCellValue("ФИПИ");
            row.createCell(7).setCellValue(2025);
        });
        var expected = List.of(new ExcelTaskRow(4, "2. Русь", "9", "Вопрос\n1) Событие",
                "123", "ФИПИ", 2025, "map_1.jpg", 2));

        assertEquals(expected, reader.read(file));
        try (var input = Files.newInputStream(file)) {
            assertEquals(expected, reader.read(input));
        }
    }

    @Test
    void acceptsMissingOptionalColumns() throws IOException {
        ExcelTaskRow row = reader.read(workbook(ignored -> {})).getFirst();
        assertNull(row.imagePath());
        assertEquals(0, row.imageCount());
        assertNull(row.sourceYear());
        assertNull(row.answer());
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3})
    void reportsRowWithMissingRequiredCell(int column) throws IOException {
        Path file = workbook(row -> row.getCell(column).setBlank());
        var error = assertThrows(IllegalArgumentException.class, () -> reader.read(file));
        assertTrue(error.getMessage().contains("Строка 4"));
    }

    @Test
    void rejectsInvalidYear() throws IOException {
        Path file = workbook(row -> row.createCell(7).setCellValue("вчера"));
        assertThrows(BadRequestException.class, () -> reader.read(file));
    }

    @Test
    void rejectsCalculatedImagePath() throws IOException {
        Path file = workbook(row -> row.createCell(4).setCellFormula("HYPERLINK(\"map\"&C4,\"Карта\")"));
        assertThrows(BadRequestException.class, () -> reader.read(file));
    }
}
