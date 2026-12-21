package com.example.catalog.web.conversion;

import com.example.catalog.model.Sku;
import org.apache.struts2.conversion.TypeConversionException;
import org.apache.struts2.util.StrutsTypeConverter;

import java.util.Map;

/**
 * Struts type converter between the {@code product.sku} request parameter and {@link Sku}.
 *
 * <p>Registered for every {@code Sku} property in {@code struts-conversion.properties}. When the text is not
 * a valid SKU it throws {@link TypeConversionException}; the {@code conversionError} interceptor then adds the
 * field error {@code invalid.fieldvalue.product.sku} from the resource bundle and the form is shown again with
 * the value the user typed.
 */
public class SkuConverter extends StrutsTypeConverter {

    @Override
    @SuppressWarnings("rawtypes")
    public Object convertFromString(Map context, String[] values, Class toClass) {
        if (values == null || values.length == 0 || values[0] == null || values[0].isBlank()) {
            return null;
        }
        try {
            return Sku.of(values[0]);
        } catch (IllegalArgumentException e) {
            throw new TypeConversionException(e.getMessage(), e);
        }
    }

    @Override
    @SuppressWarnings("rawtypes")
    public String convertToString(Map context, Object value) {
        return value == null ? "" : ((Sku) value).getValue();
    }
}
