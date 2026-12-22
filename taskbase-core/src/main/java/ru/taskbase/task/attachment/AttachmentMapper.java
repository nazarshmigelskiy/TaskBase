package ru.taskbase.task.attachment;

import lombok.experimental.UtilityClass;

@UtilityClass
public class AttachmentMapper {
    public static TaskAttachmentDto toDto(TaskAttachment attachment) {
        Long attachmentId = attachment.getId();
        return new TaskAttachmentDto(
                attachment.getId(), attachment.getOriginalName(),
                "/attachments/" + attachmentId
        );
    }
}
