package ru.taskbase.theme;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ThemeMapperTest {
    @ParameterizedTest
    @CsvSource({
            "'  2. Древняя Русь  ',2,Древняя Русь",
            "2.10. Культура,2.10,Культура",
            "1.2.3. Города,1.2.3,Города",
            "1917 год,,1917 год",
            "Культура России,,Культура России"
    })
    void separatesOnlyNumberedPrefixes(String input, String number, String name) {
        Theme theme = ThemeMapper.parseName(input);

        assertEquals(number, theme.getThemeNumber());
        assertEquals(name, theme.getName());
    }
}
