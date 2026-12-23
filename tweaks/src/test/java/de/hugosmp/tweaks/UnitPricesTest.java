package de.hugosmp.tweaks;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UnitPricesTest {
    @Test void parsesServerAmountsAndRoundsTheUnitPrice() {
        assertEquals("35937500", UnitPrices.perItem("2.300.000.000", 64));
        assertEquals("15.63", UnitPrices.perItem("1.000", 64));
        assertEquals("617.28", UnitPrices.perItem("1.234,56", 2));
        assertEquals("617.28", UnitPrices.perItem("1,234.56", 2));
        assertEquals("0.01", UnitPrices.perItem("0,50", 64));
    }

    @Test void skipsMalformedAmountsAndSingleItems() {
        assertNull(UnitPrices.perItem("1.23.45", 2));
        assertNull(UnitPrices.perItem("1,234,50", 2));
        assertNull(UnitPrices.perItem("5", 1));
    }
}
