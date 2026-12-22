package ru.taskbase.task;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class KimRangeTest {
    @ParameterizedTest
    @CsvSource({"5,5,5", "'  5  ',5,5", "9-12,9,12", "9 – 12,9,12", "9—12,9,12", "3-3,3,3"})
    void parsesInclusiveBounds(String number, int from, int to) {
        assertEquals(new KimRange(from, to), KimRange.parse(number));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "12-9", "0", "не формат ЕГЭ", "-1", "3-4-5", "2147483648"})
    void leavesInvalidNumbersOutsideKimSearch(String number) {
        assertEquals(new KimRange(null, null), KimRange.parse(number));
    }
}
