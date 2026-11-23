package ru.taskbase.task.importer;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Path;

public class ExcelImportRunner {
    @Component
    @Profile("excel-import")
    @RequiredArgsConstructor
    public class ExcelImportRunner implements ApplicationRunner {

        private final TaskImportService taskImportService;

        @Override
        public void run(ApplicationArguments args) throws IOException {
            var files = args.getOptionValues("import-file");
            if (files == null || files.size() != 1 || files.getFirst().isBlank()) {
                throw new IllegalArgumentException("Укажи путь через --import-file");
            }

            Path file = Path.of(files.getFirst());
            var rows = new ExcelTaskReader().read(file);
            var tasks = taskImportService.importTasks(rows);

            System.out.println("Сохранено заданий: " + tasks.size());
        }
    }
}
