package com.example.catalog.web.conversion;

import org.apache.struts2.conversion.TypeConversionException;
import org.apache.struts2.util.StrutsTypeConverter;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;

/**
 * Converts {@link LocalDate} to and from ISO {@code yyyy-MM-dd}, the format an HTML {@code <input type="date">}
 * sends and expects whatever the user's locale is. Registered in {@code struts-conversion.properties}.
 */
public class IsoLocalDateConverter extends StrutsTypeConverter {

    @Override
    @SuppressWarnings("rawtypes")
    public Object convertFromString(Map context, String[] values, Class toClass) {
        if (values == null || values.length == 0 || values[0] == null || values[0].isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(values[0].trim());
        } catch (DateTimeParseException e) {
            throw new TypeConversionException(e.getMessage(), e);
        }
    }

    @Override
    @SuppressWarnings("rawtypes")
    public String convertToString(Map context, Object value) {
        return value == null ? "" : value.toString();
    }
}
