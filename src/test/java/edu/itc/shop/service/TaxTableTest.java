package edu.itc.shop.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TaxTableTest {

    @Test
    void loadsRatesAndHandlesNoVatCountry() {
        TaxTable table = TaxTable.load("eu-2026");

        assertThat(table.rateFor("DE")).isEqualTo(19);
        assertThat(table.rateFor("")).isZero();
        assertThatThrownBy(() -> table.rateFor("XX")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> table.rateFor(null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsUnknownTable() {
        assertThatThrownBy(() -> TaxTable.load("missing"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unknown tax table");
    }
}
