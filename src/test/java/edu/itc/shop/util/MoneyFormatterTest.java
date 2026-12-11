package edu.itc.shop.util;

import java.util.Locale;

import edu.itc.shop.domain.Money;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MoneyFormatterTest {

    @Test
    void formatsCurrencyForLocale() {
        assertThat(new MoneyFormatter(Locale.GERMANY).format(Money.of("49.90")))
                .isEqualTo("49,90 €");
        assertThat(new MoneyFormatter(Locale.US).format(Money.of("49.90")))
                .isEqualTo("€49.90");
    }
}
