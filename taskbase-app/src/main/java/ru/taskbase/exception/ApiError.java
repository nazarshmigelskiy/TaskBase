package ru.taskbase.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;
import ru.taskbase.util.TaskConstants;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@AllArgsConstructor
public class ApiError {
    private final List<String> errors;
    private final String message;
    private final String reason;
    private final HttpStatus status;
    @JsonFormat(pattern = TaskConstants.TIME_FORMAT_PATTERN)
    private final LocalDateTime timestamp;
}
