package ru.taskbase.task.importer;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Component
@Profile("excel-import")
@RequiredArgsConstructor
public class ExcelImportRunner implements ApplicationRunner {

    private final TaskImportService taskImportService;

    @Override
    public void run(ApplicationArguments args) throws IOException, NoSuchAlgorithmException {
        var files = args.getOptionValues("import-file");
        if (files == null || files.size() != 1 || files.getFirst().isBlank()) {
            throw new IllegalArgumentException("Укажи путь через --import-file");
        }

        Path file = Path.of(files.getFirst());
        byte[] fileBytes = Files.readAllBytes(file);

        byte[] digest = MessageDigest.getInstance("SHA-256").digest(fileBytes);
        String fileHash = HexFormat.of().formatHex(digest);

        var rows = new ExcelTaskReader().read(new ByteArrayInputStream(fileBytes));
        var tasks = taskImportService.importTasks(fileHash, rows);
        if (tasks.isEmpty()) {
            System.out.println("Файл уже импортирован");
        } else {
            System.out.println("Сохранено заданий: " + tasks.getAsInt());
        }

    }
}

