package ru.taskbase.task;

import java.util.regex.Pattern;

public record KimRange(Integer from,
                       Integer to) {
    private static final Pattern NUMBER_OR_RANGE = Pattern.compile(
            "([1-9][0-9]*)(?:\\s*[-–—]\\s*([1-9][0-9]*))?"
    );

    public static KimRange parse(String taskNumber) {
        if (taskNumber == null) {
            return new KimRange(null, null);
        }

        var matcher = NUMBER_OR_RANGE.matcher(taskNumber.strip());
        if (!matcher.matches()) {
            return new KimRange(null, null);
        }

        try {
            int from = Integer.parseInt(matcher.group(1));
            String upperBound = matcher.group(2);
            int to = upperBound == null ? from : Integer.parseInt(upperBound);

            if (from > to) {
                return new KimRange(null, null);
            }

            return new KimRange(from, to);
        } catch (NumberFormatException e) {
            return new KimRange(null, null);
        }
    }
}

