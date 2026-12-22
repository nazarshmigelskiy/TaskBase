package ru.taskbase.task.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.taskbase.exception.BadRequestException;
import ru.taskbase.storage.AttachmentStorage;
import ru.taskbase.storage.DataDirectory;
import ru.taskbase.task.attachment.PreparedAttachment;
import ru.taskbase.task.dto.NewTaskDto;
import ru.taskbase.task.dto.TaskDto;
import ru.taskbase.task.dto.UpdateTaskDto;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class TaskUploadServiceImpl implements TaskUploadService {
    private final TaskService taskService;
    private final DataDirectory dataDirectory;
    private final AttachmentStorage attachmentStorage;

    @Override
    public TaskDto create(NewTaskDto newTask, List<MultipartFile> images) throws IOException {
        return withUploadedImages(images, attachments -> taskService.create(newTask, attachments));
    }

    @Override
    public TaskDto update(long id, UpdateTaskDto task, List<MultipartFile> images) throws IOException {
        return withUploadedImages(images, attachments -> taskService.update(id, task, attachments));
    }

    private TaskDto withUploadedImages(
            List<MultipartFile> images, Function<List<PreparedAttachment>, TaskDto> save
    ) throws IOException {
        if (images.isEmpty()) {
            return save.apply(List.of());
        }

        Path uploadDir = dataDirectory.attachments()
                .resolve(UUID.randomUUID().toString());

        try {
            Files.createDirectories(uploadDir);
            List<PreparedAttachment> attachments = parseAttachments(uploadDir, images);
            return save.apply(attachments);
        } catch (IOException | RuntimeException error) {
            try {
                attachmentStorage.deleteDirectory(uploadDir);
            } catch (IOException | RuntimeException cleanupError) {
                error.addSuppressed(cleanupError);
            }
            throw error;
        }
    }

    private List<PreparedAttachment> parseAttachments(
            Path uploadDir, List<MultipartFile> images) throws IOException {
        List<PreparedAttachment> attachments = new ArrayList<>();

        for (int i = 0; i < images.size(); i++) {
            MultipartFile image = images.get(i);
            int sortOrder = i + 1;
            String storedName = sortOrder + detectExtension(image);
            Path destination = uploadDir.resolve(storedName);

            try (var input = image.getInputStream()) {
                Files.copy(input, destination);
            }

            String relativePath = dataDirectory.relativePath(destination);
            attachments.add(new PreparedAttachment(
                    relativePath, image.getOriginalFilename(), sortOrder));
        }

        return attachments;
    }

    private String detectExtension(MultipartFile image) throws IOException {
        if (image.isEmpty()) {
            throw new BadRequestException("Файл изображения пустой");
        }

        try (var stream = image.getInputStream();
             var imageInput = ImageIO.createImageInputStream(stream)) {

            if (imageInput == null) {
                throw new BadRequestException("Не удалось прочитать изображение");
            }

            var readers = ImageIO.getImageReaders(imageInput);
            if (!readers.hasNext()) {
                throw new BadRequestException("Файл не распознан как изображение");
            }

            ImageReader reader = readers.next();

            try {
                reader.setInput(imageInput);
                String extension = switch (reader.getFormatName().toUpperCase(Locale.ROOT)) {
                    case "PNG" -> ".png";
                    case "JPEG" -> ".jpg";
                    default -> throw new BadRequestException("Поддерживаются только PNG и JPEG");
                };
                reader.read(0);
                return extension;
            } catch (IOException e) {
                throw new BadRequestException("Файл изображения поврежден", e);
            } finally {
                reader.dispose();
            }
        }
    }

}
