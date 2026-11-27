package ru.taskbase.task.importer;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import ru.taskbase.task.attachment.PreparedAttachment;
import ru.taskbase.task.attachment.PreparedTaskRow;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

@Component
@Profile("excel-import")
@RequiredArgsConstructor
public class ExcelImportRunner implements ApplicationRunner {

    private final TaskImportService taskImportService;
    @PersistenceContext
    private EntityManager entityManager;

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

        if (taskImportService.isImported(fileHash)) {
            System.out.println("Файл уже импортирован");
            return;
        }

        var rows = new ExcelTaskReader().read(new ByteArrayInputStream(fileBytes));


        Path dataDir = Path.of("data").toAbsolutePath().normalize();
        Path importDir = dataDir.resolve("attachments")
                .resolve(UUID.randomUUID().toString());

        OptionalInt result;

        try {
            List<PreparedTaskRow> preparedRows = new ArrayList<>();

            for (ExcelTaskRow row : rows) {
                List<Path> images = ExcelImageResolver.resolve(file, row);
                List<PreparedAttachment> attachments = new ArrayList<>();

                if (!images.isEmpty()) {
                    Path rowDir = importDir.resolve(Integer.toString(row.rowNumber()));
                    Files.createDirectories(rowDir);

                    for (int index = 0; index < images.size(); index++) {
                        Path source = images.get(index);
                        String originalName = source.getFileName().toString();
                        Path destination = rowDir.resolve(originalName);

                        Files.copy(source, destination);

                        String relativePath = dataDir.relativize(destination)
                                .toString().replace('\\', '/');

                        attachments.add(new PreparedAttachment(
                                relativePath, originalName, index + 1));
                    }
                }

                preparedRows.add(new PreparedTaskRow(row, attachments));
            }

            result = taskImportService.importTasks(fileHash, preparedRows);
        } catch (IOException | RuntimeException e) {
            try {
                deleteImportDirectory(importDir);
            } catch (IOException | RuntimeException cleanupFailure) {
                e.addSuppressed(cleanupFailure);
            }
            throw e;
        }

        if (result.isEmpty()) {
            deleteImportDirectory(importDir);
            System.out.println("Файл уже импортирован");
            return;
        }

        System.out.println("Сохранено заданий: " + result.getAsInt());
    }

    private void deleteImportDirectory(Path importDir) throws IOException {
        if (Files.notExists(importDir)) {
            return;
        }

        List<Path> paths;
        try (var walk = Files.walk(importDir)) {
            paths = walk.sorted(Comparator.comparingInt(Path::getNameCount).reversed())
                    .toList();
        }

        for (Path path : paths) {
            Files.deleteIfExists(path);
        }
    }
}

