package com.example.catalog.web;

import com.example.catalog.model.Sku;
import com.example.catalog.web.conversion.DecimalConverter;
import com.example.catalog.web.conversion.IsoLocalDateConverter;
import com.example.catalog.web.conversion.SkuConverter;
import org.apache.struts2.conversion.TypeConversionException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConvertersTest {

    private final SkuConverter sku = new SkuConverter();
    private final IsoLocalDateConverter date = new IsoLocalDateConverter();

    @Test
    void skuIsTrimmedAndUpperCased() {
        assertEquals(Sku.of("ELE-1001"), sku.convertFromString(Map.of(), new String[] {"  ele-1001 "}, Sku.class));
        assertEquals("ELE-1001", sku.convertToString(Map.of(), Sku.of("ELE-1001")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"E-1", "ELE1001", "ELEC-1001", "ELE-10010", "123-ABCD"})
    void invalidSkuIsAConversionError(String text) {
        assertThrows(TypeConversionException.class,
                () -> sku.convertFromString(Map.of(), new String[] {text}, Sku.class));
    }

    @Test
    void blankSkuConvertsToNullSoTheRequiredValidatorReportsIt() {
        assertNull(sku.convertFromString(Map.of(), new String[] {" "}, Sku.class));
    }

    @ParameterizedTest
    @ValueSource(strings = {"1234.50", "1234,50", "1,234.50", " 1 234,50 "})
    void decimalsAreAcceptedWithEitherSeparator(String text) {
        DecimalConverter decimal = new DecimalConverter();
        assertEquals(new BigDecimal("1234.50"),
                decimal.convertFromString(Map.of(), new String[] {text}, BigDecimal.class));
    }

    @Test
    void decimalsRenderInPlainFormAndRejectText() {
        DecimalConverter decimal = new DecimalConverter();
        assertEquals("129.50", decimal.convertToString(Map.of(), new BigDecimal("129.50")));
        assertThrows(TypeConversionException.class,
                () -> decimal.convertFromString(Map.of(), new String[] {"abc"}, BigDecimal.class));
    }

    @Test
    void isoDates() {
        assertEquals(LocalDate.of(2026, 12, 21),
                date.convertFromString(Map.of(), new String[] {"2026-12-21"}, LocalDate.class));
        assertEquals("2026-02-03", date.convertToString(Map.of(), LocalDate.of(2026, 2, 3)));
        assertNull(date.convertFromString(Map.of(), new String[] {""}, LocalDate.class));
        assertThrows(TypeConversionException.class,
                () -> date.convertFromString(Map.of(), new String[] {"21/12/2026"}, LocalDate.class));
    }
}
