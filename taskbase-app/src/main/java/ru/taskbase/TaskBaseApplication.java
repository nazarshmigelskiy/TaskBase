package ru.taskbase;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import javax.swing.JOptionPane;
import java.awt.EventQueue;
import java.net.URI;

@SpringBootApplication
public class TaskBaseApplication {
    public static void main(String[] args) {
        boolean launchedFromExe = System.getProperty("jpackage.app-path") != null;
        ConfigurableApplicationContext context;
        try {
            context = new SpringApplicationBuilder(TaskBaseApplication.class)
                    .headless(!launchedFromExe)
                    .run(args);
        } catch (RuntimeException failure) {
            if (launchedFromExe) {
                JOptionPane.showMessageDialog(null,
                        "Не удалось запустить банк заданий. Проверьте, не запущен ли уже TaskBase "
                                + "в трее, и закройте импортёр Excel.",
                        "TaskBase", JOptionPane.ERROR_MESSAGE);
            }
            throw failure;
        }

        if (launchedFromExe) {
            String port = context.getEnvironment().getRequiredProperty("local.server.port");
            URI address = URI.create("http://127.0.0.1:" + port + "/");
            EventQueue.invokeLater(() -> new TaskBaseTray(address).start());
        }
    }
}
