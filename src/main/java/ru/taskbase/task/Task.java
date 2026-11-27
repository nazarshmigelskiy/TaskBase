package ru.taskbase.task;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import ru.taskbase.theme.Theme;

import java.time.LocalDateTime;

@RequiredArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "tasks")
public class Task {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String description;
    private String taskNumber;
    private String source;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "theme_id")
    private Theme theme;
    private boolean used;
    private Integer sourceYear;
    private String answer;
    private LocalDateTime createdOn;
    @Column(name = "kim_from")
    private Integer kimFrom;
    @Column(name = "kim_to")
    private Integer kimTo;
    private Boolean favorite;

}
