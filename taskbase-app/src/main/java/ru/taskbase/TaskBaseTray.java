package ru.taskbase;

import javax.swing.JOptionPane;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URI;

record TaskBaseTray(URI address) {
    void start() {
        boolean installed = installIcon();
        openHomePage();
        if (!installed) {
            showControls();
        }
    }

    private boolean installIcon() {
        if (!SystemTray.isSupported()) {
            return false;
        }
        try {
            SystemTray tray = SystemTray.getSystemTray();
            PopupMenu menu = new PopupMenu();
            MenuItem open = new MenuItem("Открыть банк заданий");
            open.addActionListener(event -> openHomePage());
            menu.add(open);
            menu.addSeparator();
            MenuItem exit = new MenuItem("Выход");
            menu.add(exit);

            TrayIcon icon = new TrayIcon(bookIcon(), "TaskBase — банк заданий по истории", menu);
            icon.setImageAutoSize(true);
            icon.addActionListener(event -> openHomePage());
            exit.addActionListener(event -> {
                tray.remove(icon);
                shutdown();
            });
            tray.add(icon);
            return true;
        } catch (AWTException | SecurityException | UnsupportedOperationException e) {
            return false;
        }
    }

    private void showControls() {
        String[] actions = {"Открыть банк заданий", "Выход"};
        while (JOptionPane.showOptionDialog(null, "TaskBase работает по адресу " + address,
                "TaskBase", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
                null, actions, actions[0]) == 0) {
            openHomePage();
        }
        shutdown();
    }

    private void openHomePage() {
        try {
            Desktop.getDesktop().browse(address);
        } catch (IOException | UnsupportedOperationException | SecurityException e) {
            JOptionPane.showMessageDialog(null, "Откройте в браузере " + address,
                    "TaskBase", JOptionPane.WARNING_MESSAGE);
        }
    }

    private static void shutdown() {
        // Spring closes the web server and database pool in its JVM shutdown hook.
        new Thread(() -> System.exit(0), "taskbase-exit").start();
    }

    private static Image bookIcon() {
        var image = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(0x285487));
            g.fillRoundRect(0, 0, 32, 32, 9, 9);
            g.setColor(Color.WHITE);
            g.fillRoundRect(4, 6, 11, 20, 4, 4);
            g.fillRoundRect(17, 6, 11, 20, 4, 4);
            g.setColor(new Color(0xFFB32C));
            g.fillPolygon(new int[]{20, 26, 26, 23, 20}, new int[]{6, 6, 19, 16, 19}, 5);
        } finally {
            g.dispose();
        }
        return image;
    }
}
