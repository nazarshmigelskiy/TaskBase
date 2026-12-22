package ru.taskbase;

import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import ru.taskbase.task.importer.ExcelImportRunner;

import javax.swing.*;
import java.awt.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.concurrent.ExecutionException;

@SpringBootApplication
public class ExcelImportApplication {
    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].startsWith("--")) {
            var options = new DefaultApplicationArguments(args);
            var files = options.getOptionValues("import-file");
            if (files == null || files.size() != 1 || files.getFirst().isBlank()
                    || !options.getNonOptionArgs().isEmpty()) {
                throw new IllegalArgumentException("Укажите один файл через --import-file");
            }
            System.out.println(importFile(Path.of(files.getFirst()), args));
            return;
        }

        SwingUtilities.invokeLater(() -> openImporter(args));
    }

    private static String importFile(Path file, String[] args) throws Exception {
        if (!Files.isRegularFile(file) || !Files.isReadable(file)) {
            throw new IllegalArgumentException("Не удалось открыть файл: " + file);
        }
        try (var context = new SpringApplicationBuilder(ExcelImportApplication.class)
                .headless(false).run(args)) {
            return context.getBean(ExcelImportRunner.class).run(file);
        }
    }

    private static void openImporter(String[] args) {
        if (args.length > 1) {
            showError("Перетащите одну таблицу Excel за раз.");
            return;
        }
        Path file;
        if (args.length == 0) {
            var dialog = new FileDialog((Frame) null, "Выберите таблицу с заданиями", FileDialog.LOAD);
            dialog.setFile("*.xlsx");
            dialog.setVisible(true);
            var selected = dialog.getFiles();
            dialog.dispose();
            if (selected.length == 0) {
                return;
            }
            file = selected[0].toPath();
        } else {
            file = Path.of(args[0]);
        }

        var progress = new JDialog((Frame) null, "TaskBase — импорт из Excel");
        progress.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        var label = new JLabel("Загрузка заданий…", SwingConstants.CENTER);
        label.setBorder(BorderFactory.createEmptyBorder(24, 100, 24, 100));
        progress.add(label);
        progress.pack();
        progress.setLocationRelativeTo(null);
        progress.setVisible(true);

        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return importFile(file, new String[0]);
            }

            @Override
            protected void done() {
                progress.dispose();
                try {
                    JOptionPane.showMessageDialog(null, get(), "TaskBase — импорт из Excel",
                            JOptionPane.INFORMATION_MESSAGE);
                } catch (ExecutionException e) {
                    e.getCause().printStackTrace();
                    showError(errorMessage(e.getCause()));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    showError("Импорт прерван.");
                }
            }
        }.execute();
    }

    static String errorMessage(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sql && sql.getErrorCode() == 90020) {
                return "База занята. Закройте TaskBase или другой импортёр и повторите импорт.";
            }
        }
        return "Не удалось импортировать таблицу.\n" + error.getMessage();
    }

    private static void showError(String message) {
        JOptionPane.showMessageDialog(null, message, "TaskBase — ошибка импорта", JOptionPane.ERROR_MESSAGE);
    }
}
