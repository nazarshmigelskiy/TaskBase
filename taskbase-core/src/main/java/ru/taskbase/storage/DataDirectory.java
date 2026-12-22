package ru.taskbase.storage;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.file.Path;

@Component
@Slf4j
public class DataDirectory {
    private final Path root;

    public DataDirectory(@Value("${taskbase.data-dir}") String directory) {
        root = Path.of(directory).normalize();
        if (!root.isAbsolute()) {
            throw new IllegalArgumentException("Для taskbase.data-dir нужен абсолютный путь");
        }
        log.info("Папка данных TaskBase: {}", root);
    }

    public Path attachments() {
        return root.resolve("attachments");
    }

    public String relativePath(Path file) {
        return root.relativize(file).toString().replace('\\', '/');
    }

    public Path resolveAttachment(String relativePath) {
        Path path = Path.of(relativePath);
        Path file = root.resolve(path).normalize();
        if (path.getRoot() != null || !file.startsWith(attachments()) || file.equals(attachments())) {
            throw new IllegalArgumentException("Некорректный путь вложения: " + relativePath);
        }
        return file;
    }
}
