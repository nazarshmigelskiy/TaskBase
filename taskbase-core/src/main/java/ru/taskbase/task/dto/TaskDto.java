package ru.taskbase.task.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.taskbase.util.TaskConstants;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TaskDto {
    private Long id;
    private String description;
    private String taskNumber;
    private String source;
    private String theme;
    private boolean used;
    private Integer sourceYear;
    private String answer;
    @JsonFormat(pattern = TaskConstants.TIME_FORMAT_PATTERN)
    private LocalDateTime createdOn;
    private boolean favorite;
    private Long themeId;
}
