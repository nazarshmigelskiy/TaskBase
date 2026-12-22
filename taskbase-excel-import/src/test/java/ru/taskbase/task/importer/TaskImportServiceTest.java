package ru.taskbase.task.importer;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import ru.taskbase.exception.NotFoundException;
import ru.taskbase.storage.AttachmentStorage;
import ru.taskbase.storage.DataDirectory;
import ru.taskbase.task.attachment.PreparedAttachment;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:importTests")
class TaskImportServiceTest {
    @TempDir static Path directory;

    @DynamicPropertySource
    static void storage(DynamicPropertyRegistry registry) {
        registry.add("taskbase.data-dir", () -> directory.toString());
    }

    @Autowired ExcelImportRunner runner;
    @Autowired TaskImportService service;
    @Autowired DataDirectory data;
    @Autowired AttachmentStorage storage;
    @Autowired JdbcTemplate db;

    @Test
    void failedAttachmentInsertRollsBackTasksThemeAndHash() {
        var row = new ExcelTaskRow(2, "3. Смутное время", "9", "Вопрос", null, null, null, null, 0);
        var first = new PreparedAttachment("attachments/a.jpg", "a.jpg", 1);
        var duplicate = new PreparedAttachment("attachments/b.jpg", "b.jpg", 1);
        var invalid = new PreparedTaskRow(row, List.of(first, duplicate));
        int tasksBefore = db.queryForObject("select count(*) from tasks", Integer.class);
        int filesBefore = db.queryForObject("select count(*) from task_attachments", Integer.class);

        assertThrows(DataIntegrityViolationException.class,
                () -> service.importTasks("duplicate-position", List.of(invalid)));

        assertFalse(service.isImported("duplicate-position"));
        assertEquals(tasksBefore, db.queryForObject("select count(*) from tasks", Integer.class));
        assertEquals(filesBefore, db.queryForObject("select count(*) from task_attachments", Integer.class));
        assertEquals(0, db.queryForObject("select count(*) from themes where name = 'Смутное время'", Integer.class));
    }

    @Test
    void cleansFailedBatchAllowsRetryAndSkipsRenamedCopy() throws Exception {
        Path file = directory.resolve("история.xlsx");
        try (var book = new XSSFWorkbook(); var output = Files.newOutputStream(file)) {
            var sheet = book.createSheet();
            for (int i = 1; i <= 2; i++) {
                var row = sheet.createRow(i);
                row.createCell(1).setCellValue("2. Русь");
                row.createCell(2).setCellValue("9–12");
                row.createCell(3).setCellValue("Вопрос " + i);
                row.createCell(4).setCellFormula("HYPERLINK(\"map" + i + ".png\")");
            }
            book.write(output);
        }
        Files.writeString(directory.resolve("map1.png"), "first");
        assertThrows(NotFoundException.class, () -> runner.run(file));
        try (var children = Files.list(data.attachments())) {
            assertEquals(0, children.count());
        }

        Files.writeString(directory.resolve("map2.png"), "second");
        assertEquals("Сохранено заданий: 2\nИзображений: 2", runner.run(file));
        Path copy = Files.copy(file, directory.resolve("копия.xlsx"));
        assertEquals("Файл уже импортирован", runner.run(copy));

        assertEquals(1, db.queryForObject("select count(*) from excel_imports", Integer.class));
        assertEquals(1, db.queryForObject("select count(*) from themes", Integer.class));
        assertEquals(2, db.queryForObject("select count(*) from tasks where kim_from=9 and kim_to=12", Integer.class));
        var paths = db.queryForList("select relative_path from task_attachments order by original_name", String.class);
        assertEquals(2, paths.size());
        assertEquals("first", Files.readString(data.resolveAttachment(paths.get(0))));
        assertEquals("second", Files.readString(data.resolveAttachment(paths.get(1))));
        try (var files = Files.walk(data.attachments())) {
            assertEquals(2, files.filter(Files::isRegularFile).count());
        }
    }
}
