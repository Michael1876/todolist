package com.example.todolist.util;

import java.util.regex.Pattern;

public class ColorUtils {

    // Регулярное выражение для проверки HEX-цвета (#RRGGBB или #RGB)
    private static final String HEX_PATTERN = "^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{3})$";
    private static final Pattern pattern = Pattern.compile(HEX_PATTERN);

    /**
     * Проверяет, является ли строка корректным HEX-кодом цвета.
     * @param colorStr Строка для проверки
     * @return true, если цвет корректный
     */
    public static boolean isValidHexColor(String colorStr) {
        if (colorStr == null) {
            return false;
        }
        return pattern.matcher(colorStr).matches();
    }

    /**
     * Возвращает цвет по умолчанию, если переданный некорректен.
     */
    public static String sanitizeColor(String colorStr) {
        return isValidHexColor(colorStr) ? colorStr : "#808080"; // Серый по умолчанию
    }
}