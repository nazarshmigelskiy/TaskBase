package ru.taskbase.task.attachment;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import ru.taskbase.exception.NotFoundException;
import ru.taskbase.task.repository.TaskRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AttachmentServiceImpl implements AttachmentService {
    private final AttachmentRepository attachmentRepository;
    private final TaskRepository taskRepository;

    @Override
    public List<TaskAttachmentDto> getAttachmentsByTaskId(Long id) {
        if (!taskRepository.existsById(id)) throw new NotFoundException("Задание не найдено");

        return attachmentRepository.findAllByTaskIdOrderBySortOrderAsc(id).stream()
                .map(AttachmentMapper::toDto)
                .toList();
    }

    @Override
    public Resource getAttachment(Long id) {
        TaskAttachment attachment = attachmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Вложение не найдено"));
        Path dataDir = Path.of("data").toAbsolutePath().normalize();
        Path file = dataDir.resolve(attachment.getRelativePath()).normalize();

        if (!file.startsWith(dataDir.resolve("attachments")) || !Files.isRegularFile(file)) {
            throw new NotFoundException("Вложение не найдено");
        }

        return new FileSystemResource(file);
    }
}
