package com.runningtracker.domain;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.time.YearMonth;

/**
 * Maps a {@link YearMonth} to the {@code YYYY-MM} text stored in {@code monthly_goals.goal_month}
 * (REQ-F-15).
 *
 * <p>A Goal Month carries no day or time, so a date column would store a meaningless day. The text
 * form is fixed-width and therefore sorted correctly by a plain string comparison.
 *
 * <pre>{@code
 * YearMonth.of(2026, 11)  ->  "2026-11"
 * }</pre>
 */
@Converter
public class YearMonthConverter implements AttributeConverter<YearMonth, String> {

    /**
     * Converts a Goal Month to its database form.
     *
     * @param attribute the Month to store, or {@code null}
     * @return the {@code YYYY-MM} text, or {@code null} when the input is {@code null}
     */
    @Override
    public String convertToDatabaseColumn(YearMonth attribute) {
        return attribute == null ? null : attribute.toString();
    }

    /**
     * Converts a stored Goal Month back to a {@link YearMonth}.
     *
     * @param dbData the stored {@code YYYY-MM} text, or {@code null}
     * @return the parsed Month, or {@code null} when the stored value is {@code null}
     * @throws java.time.format.DateTimeParseException if the stored value is not a valid {@code
     *     YYYY-MM} Month
     */
    @Override
    public YearMonth convertToEntityAttribute(String dbData) {
        return dbData == null ? null : YearMonth.parse(dbData);
    }
}
