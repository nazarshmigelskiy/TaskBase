package ru.taskbase.task.attachment;

import org.springframework.core.io.Resource;

import java.util.List;

public interface AttachmentService {

    List<TaskAttachmentDto> getAttachmentsByTaskId(Long id);

    Resource getAttachment(Long id);
}
