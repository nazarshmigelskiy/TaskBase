package ru.taskbase.task.importer;

import lombok.experimental.UtilityClass;
import ru.taskbase.exception.BadRequestException;
import ru.taskbase.exception.NotFoundException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@UtilityClass
public class ExcelImageResolver {
    public static List<Path> resolve(Path excelFile, ExcelTaskRow row) {
        if (row.imagePath() == null) return List.of();

        Path imageFile = resolveImagePath(excelFile, row);

        if (!Files.isRegularFile(imageFile)) throw new NotFoundException(
                "Изображение не найдено: строка: " + row.rowNumber()
                        + " , имя файла: " + imageFile.getFileName().toString());
        if (row.imageCount() == 1) return List.of(imageFile);

        List<Path> images = new ArrayList<>();
        images.add(imageFile);


        String fileName = imageFile.getFileName().toString();
        var matcher = Pattern.compile("^(.+)_1(\\.[^.]+)$").matcher(fileName);

        if (!matcher.matches()) {
            throw new BadRequestException(
                    "Строка " + row.rowNumber() + ": имя первого файла должно заканчиваться на _1 перед расширением");
        }

        String baseName = matcher.group(1);
        String extension = matcher.group(2);

        for (int number = 2; number <= row.imageCount(); number++) {
            String nextName = baseName + "_" + number + extension;
            images.add(imageFile.resolveSibling(nextName));
        }

        for (Path image : images) {
            if (!Files.isRegularFile(image)) throw new NotFoundException(
                    "Изображение не найдено: строка: " + row.rowNumber()
                    + " , имя файла: " + image.getFileName().toString());
        }

        return images;
    }


    private static Path resolveImagePath(Path excelFile, ExcelTaskRow row) {
        Path workbookDir = excelFile.toAbsolutePath().normalize().getParent();
        Path relativePath = Path.of(row.imagePath());

        if (relativePath.getRoot() != null) {
            throw new BadRequestException(
                    "Строка " + row.rowNumber() + ": ожидается относительный путь к изображению");
        }

        Path imageFile = workbookDir.resolve(relativePath).normalize();
        if (!imageFile.startsWith(workbookDir)) {
            throw new BadRequestException(
                    "Строка " + row.rowNumber() + ": путь выходит за пределы папки таблицы");
        }

        return imageFile;
    }
}
