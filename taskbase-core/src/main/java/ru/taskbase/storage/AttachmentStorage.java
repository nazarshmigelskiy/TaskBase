package ru.taskbase.storage;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AttachmentStorage {
    private final DataDirectory dataDirectory;

    public void deleteDirectory(Path importDir) throws IOException {
        Path absolutePath = importDir.toAbsolutePath().normalize();
        Path dataDir = dataDirectory.attachments();
        if (!absolutePath.startsWith(dataDir) || absolutePath.equals(dataDir)) {
            throw new IllegalArgumentException("Некорректный путь директории");
        }
        if (Files.notExists(absolutePath)) {
            return;
        }
        List<Path> paths;
        try (var walk = Files.walk(absolutePath)) {
            paths = walk.sorted(Comparator.comparingInt(Path::getNameCount).reversed())
                    .toList();
        }

        for (Path path : paths) {
            Files.deleteIfExists(path);
        }
    }

}
