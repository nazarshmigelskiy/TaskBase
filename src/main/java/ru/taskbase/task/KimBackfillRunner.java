package ru.taskbase.task;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import ru.taskbase.task.service.TaskService;

@Component
@Profile("kim-backfill")
@RequiredArgsConstructor
public class KimBackfillRunner implements ApplicationRunner {
    private final TaskService taskService;

    @Override
    public void run(ApplicationArguments args) {
        int updated = taskService.backfillKimRanges();
        System.out.println("Заполнены границы КИМ у заданий: " + updated);
    }
}
