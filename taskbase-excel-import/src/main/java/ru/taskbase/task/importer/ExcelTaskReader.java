package ru.taskbase.task.importer;

import org.apache.poi.ss.usermodel.*;
import ru.taskbase.exception.BadRequestException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class ExcelTaskReader {

    private static final Pattern IMAGE_LINK = Pattern.compile(
            "^HYPERLINK\\s*\\(\\s*\"([^\"]+)\"\\s*(?:[,;]\\s*\"([^\"]*)\"\\s*)?\\)\\s*$",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern IMAGE_COUNT = Pattern.compile(
            "\\((\\d+)\\s+файл(?:а|ов)?\\)",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );

    private record ImageLink(String path, int count) {}

    public List<ExcelTaskRow> read(Path file) throws IOException {
        try (Workbook workbook = WorkbookFactory.create(file.toFile(), null, true)) {
            return readSheet(workbook.getSheetAt(0));
        }
    }

    public List<ExcelTaskRow> read(InputStream input) throws IOException {
        try (Workbook workbook = WorkbookFactory.create(input)) {
            return readSheet(workbook.getSheetAt(0));
        }
    }


    private List<ExcelTaskRow> readSheet(Sheet sheet) throws IOException {
        List<ExcelTaskRow> tasks = new ArrayList<>();
        DataFormatter formatter = new DataFormatter();


        for (int index = 1; index <= sheet.getLastRowNum(); index++) {
            Row row = sheet.getRow(index);
            if (row == null) {
                continue;
            }
            int rowNumber = index + 1;

            var imageLink = readImagePath(row.getCell(4), rowNumber);

            String theme = text(row, 1, formatter);
            String taskNumber = text(row, 2, formatter);
            String description = text(row, 3, formatter);
            String imagePatch = imageLink.path;
            String answer = text(row, 5, formatter);
            String source = text(row, 6, formatter);
            String sourceYear = text(row, 7, formatter);

            if (theme == null && taskNumber == null && description == null
                    && answer == null && source == null && sourceYear == null && imagePatch == null) {
                continue;
            }


            if (theme == null || taskNumber == null || description == null) {
                throw new IllegalArgumentException(
                        "Строка " + rowNumber + ": нужны тема, номер КИМ и условие");
            }

            tasks.add(new ExcelTaskRow(
                    rowNumber,
                    theme,
                    taskNumber,
                    description,
                    answer,
                    source,
                    parseYear(sourceYear, rowNumber),
                    imagePatch,
                    imageLink.count
            ));
        }

        return tasks;
    }

    private ImageLink readImagePath(Cell cell, int rowNumber) {
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            return new ImageLink(null, 0);
        }
        if (cell.getCellType() == CellType.STRING &&
                cell.getStringCellValue().isBlank()) {
            return new ImageLink(null, 0);
        }

        if (cell.getCellType() == CellType.FORMULA) {
            String formula = cell.getCellFormula();
            var matcher = IMAGE_LINK.matcher(formula);
            if (matcher.find()) {
                String imagePath = matcher.group(1);
                String label = matcher.group(2);

                int imageCount = 1;
                if (label != null) {
                    var countMatcher = IMAGE_COUNT.matcher(label);
                    if (countMatcher.find()) {
                        imageCount = Integer.parseInt(countMatcher.group(1));
                    }
                }
                return new ImageLink(imagePath, imageCount);
            }
        }

        throw new BadRequestException(
                "Строка " + rowNumber + ": в колонке E ожидается ссылка HYPERLINK на изображение");
    }

    private String text(Row row, int column, DataFormatter formatter) {
        String text = formatter.formatCellValue(row.getCell(column));

        if (text.isBlank()) return null;

        return text;
    }

    private Integer parseYear(String text, int rowNumber) {
        if (text == null) return null;

        try {
            return Integer.valueOf(text.strip());
        } catch (NumberFormatException e) {
            throw new BadRequestException("Строка: " + rowNumber + ". Ошибка в чтении даты");
        }
    }
}
