package edu.itc.shop.domain;

import java.math.BigDecimal;
import java.util.Currency;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyTest {

    @Test
    void roundsHalfUpAndRejectsNegativeAmounts() {
        assertThat(Money.of("10.005").amount()).isEqualByComparingTo("10.01");
        assertThatThrownBy(() -> Money.of("-0.01"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must not be negative");
    }

    @Test
    void supportsArithmeticAndPercentOff() {
        Money amount = Money.of("10.00");

        assertThat(amount.plus(Money.of("2.50"))).isEqualTo(Money.of("12.50"));
        assertThat(amount.times(3)).isEqualTo(Money.of("30.00"));
        assertThat(amount.percentOff(Percent.of(25))).isEqualTo(Money.of("7.50"));
        assertThat(amount.percentOff(Percent.of(100))).isEqualTo(Money.ZERO);
    }

    @Test
    void rejectsMissingAmountCurrencyAndMixedCurrencies() {
        assertThatThrownBy(() -> new Money(null, Money.EUR)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new Money(BigDecimal.ONE, null)).isInstanceOf(NullPointerException.class);
        Money usd = new Money(BigDecimal.ONE, Currency.getInstance("USD"));
        assertThatThrownBy(() -> Money.of("1.00").plus(usd))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("currencies differ");
    }
}
