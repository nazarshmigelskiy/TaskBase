package ru.taskbase.task.importer;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.taskbase.storage.AttachmentStorage;
import ru.taskbase.storage.DataDirectory;
import ru.taskbase.task.attachment.PreparedAttachment;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

@Component
@RequiredArgsConstructor
public class ExcelImportRunner {

    private final TaskImportService taskImportService;
    private final DataDirectory dataDirectory;
    private final AttachmentStorage attachmentStorage;

    public String run(Path file) throws IOException, NoSuchAlgorithmException {
        byte[] fileBytes = Files.readAllBytes(file);

        byte[] digest = MessageDigest.getInstance("SHA-256").digest(fileBytes);
        String fileHash = HexFormat.of().formatHex(digest);

        if (taskImportService.isImported(fileHash)) {
            return "Файл уже импортирован";
        }

        var rows = new ExcelTaskReader().read(new ByteArrayInputStream(fileBytes));


        Path importDir = dataDirectory.attachments()
                .resolve(UUID.randomUUID().toString());

        OptionalInt result;

        List<PreparedTaskRow> preparedRows = new ArrayList<>();
        try {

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

                        String relativePath = dataDirectory.relativePath(destination);

                        attachments.add(new PreparedAttachment(
                                relativePath, originalName, index + 1));
                    }
                }

                preparedRows.add(new PreparedTaskRow(row, attachments));
            }

            result = taskImportService.importTasks(fileHash, preparedRows);

        } catch (IOException | RuntimeException e) {
            try {
                attachmentStorage.deleteDirectory(importDir);
            } catch (IOException | RuntimeException cleanupFailure) {
                e.addSuppressed(cleanupFailure);
            }
            throw e;
        }

        if (result.isEmpty()) {
            attachmentStorage.deleteDirectory(importDir);
            return "Файл уже импортирован";
        }

        int images = preparedRows.stream().mapToInt(row -> row.attachments().size()).sum();
        return "Сохранено заданий: " + result.getAsInt() + "\nИзображений: " + images;
    }


}

