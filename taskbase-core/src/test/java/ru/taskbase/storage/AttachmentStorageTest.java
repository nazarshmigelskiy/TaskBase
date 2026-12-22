package ru.taskbase.storage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class AttachmentStorageTest {
    @TempDir
    Path root;
    private AttachmentStorage storage;
    private Path saved;

    @BeforeEach
    void prepare() throws IOException {
        DataDirectory data = new DataDirectory(root.toString());
        storage = new AttachmentStorage(data);
        Path existing = Files.createDirectories(data.attachments().resolve("saved"));
        saved = Files.writeString(existing.resolve("image.png"), "original");
    }

    @Test
    void cleansNestedUploadAndAllowsRetry() throws IOException {
        Path upload = root.resolve("attachments/upload");
        Files.createFile(Files.createDirectories(upload.resolve("7")).resolve("map.jpg"));

        storage.deleteDirectory(upload);
        storage.deleteDirectory(upload);

        assertFalse(Files.exists(upload));
        assertEquals("original", Files.readString(saved));
    }

    @ParameterizedTest
    @ValueSource(strings = {"attachments", ".", "attachments/saved/..", "attachments/../missing",
            "attachments-backup"})
    void rejectsPathsOutsideUploadsEvenWhenAbsent(String relative) {
        assertThrows(IllegalArgumentException.class, () -> storage.deleteDirectory(root.resolve(relative)));
        assertTrue(Files.exists(saved));
    }
}
