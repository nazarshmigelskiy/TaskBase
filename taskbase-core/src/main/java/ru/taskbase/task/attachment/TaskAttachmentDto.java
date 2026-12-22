package ru.taskbase.task.attachment;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TaskAttachmentDto {
    private Long id;
    private String originalName;
    private String url;
}
