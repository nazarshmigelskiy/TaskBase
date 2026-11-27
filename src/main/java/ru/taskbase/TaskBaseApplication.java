package ru.taskbase;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TaskBaseApplication {
    public static void main(String[] args) {
        var context = SpringApplication.run(TaskBaseApplication.class, args);
        if (context.getEnvironment().matchesProfiles("excel-import", "kim-backfill")) {
            context.close();
        }
    }
}
