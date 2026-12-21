package com.example.catalog.web.conversion;

import org.apache.struts2.conversion.TypeConversionException;
import org.apache.struts2.util.StrutsTypeConverter;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Converts {@link BigDecimal} prices independently of the user's locale. The built-in number conversion
 * follows the locale, so with French selected {@code 12.50} would be rejected and a price would be shown as
 * {@code 12,5}. This converter accepts {@code 12.50}, {@code 12,50} and {@code 1,234.50}, and always renders
 * the plain form {@code 12.50}. Registered in {@code struts-conversion.properties}.
 */
public class DecimalConverter extends StrutsTypeConverter {

    @Override
    @SuppressWarnings("rawtypes")
    public Object convertFromString(Map context, String[] values, Class toClass) {
        if (values == null || values.length == 0 || values[0] == null || values[0].isBlank()) {
            return null;
        }
        String text = values[0].strip().replace(" ", "").replace("\u00a0", "").replace("\u202f", "");
        text = text.contains(".") ? text.replace(",", "") : text.replace(',', '.');
        try {
            return new BigDecimal(text);
        } catch (NumberFormatException e) {
            throw new TypeConversionException("Not a number: " + values[0], e);
        }
    }

    @Override
    @SuppressWarnings("rawtypes")
    public String convertToString(Map context, Object value) {
        return value == null ? "" : ((BigDecimal) value).toPlainString();
    }
}
