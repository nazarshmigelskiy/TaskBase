package ru.taskbase.task.importer;

import org.apache.poi.ss.usermodel.*;
import ru.taskbase.exception.BadRequestException;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ExcelTaskReader {

    public List<ExcelTaskRow> read(Path file) throws IOException {
        List<ExcelTaskRow> tasks = new ArrayList<>();
        DataFormatter formatter = new DataFormatter();

        try (Workbook workbook = WorkbookFactory.create(file.toFile(), null, true)) {
            Sheet sheet = workbook.getSheetAt(0);

            for (int index = 1; index <= sheet.getLastRowNum(); index++) {
                Row row = sheet.getRow(index);
                if (row == null) {
                    continue;
                }

                String theme = text(row, 1, formatter);
                String taskNumber = text(row, 2, formatter);
                String description = text(row, 3, formatter);
                String answer = text(row, 5, formatter);
                String source = text(row, 6, formatter);
                String sourceYear = text(row, 7, formatter);

                if (theme == null && taskNumber == null && description == null
                        && answer == null && source == null && sourceYear == null) {
                    continue;
                }

                int rowNumber = index + 1;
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
                        parseYear(sourceYear, rowNumber)
                ));
            }
        }

        return tasks;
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
