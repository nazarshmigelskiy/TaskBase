package ru.taskbase.task.attachment;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping
public class AttachmentController {
    private final AttachmentService attachmentService;

    @GetMapping("/tasks/{taskId}/attachments")
    public List<TaskAttachmentDto> getAllAttachments(@PathVariable Long taskId) {
        return attachmentService.getAttachmentsByTaskId(taskId);
    }

    @GetMapping("/attachments/{attachmentId}")
    public ResponseEntity<Resource> getAttachment(@PathVariable Long attachmentId) {
        Resource image = attachmentService.getAttachment(attachmentId);

        MediaType contentType = MediaTypeFactory.getMediaType(image)
                .filter(type -> MediaType.IMAGE_JPEG.equals(type)
                        || MediaType.IMAGE_PNG.equals(type))
                .orElse(MediaType.APPLICATION_OCTET_STREAM);

        return ResponseEntity.ok()
                .contentType(contentType)
                .body(image);
    }

}
