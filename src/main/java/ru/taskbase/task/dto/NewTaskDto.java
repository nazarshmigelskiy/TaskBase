package ru.taskbase.task.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class NewTaskDto {
    @NotBlank
    @Size(max = 5000)
    private String description;
    @NotBlank
    @Size(max = 255)
    private String taskNumber;
    @Size(max = 255)
    private String source;
    @NotNull
    @Positive
    private Long theme;
    @NotNull
    private boolean used;
    @Positive
    private Integer sourceYear;
    @Positive
    @Size(max = 3000)
    private String answer;
}
