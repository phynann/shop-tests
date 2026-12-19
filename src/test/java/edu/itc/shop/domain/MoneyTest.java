package edu.itc.shop.domain;

import java.math.BigDecimal;
import java.util.Currency;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Money")
class MoneyTest {

    @Test
    @DisplayName("of() keeps two decimals")
    void ofKeepsScale() {
        Money m = Money.of("10.00");
        assertEquals(2, m.amount().scale());
        assertEquals(new BigDecimal("10.00"), m.amount());
    }

    @Test
    @DisplayName("plus() adds two amounts")
    void plusAddsTwoAmounts() {
        Money sum = Money.of("10.00").plus(Money.of("2.50"));
        assertEquals(Money.of("12.50"), sum);
    }

    @Test
    @DisplayName("times(3) multiplies the amount")
    void timesMultipliesTheAmount() {
        assertEquals(Money.of("30.00"), Money.of("10.00").times(3));
    }

    @Test
    @DisplayName("zero amount is allowed")
    void zeroAmountIsAllowed() {
        Money zero = Money.of("0");
        assertEquals(new BigDecimal("0.00"), zero.amount());
        assertEquals(Money.ZERO, zero);
    }

    @Test
    @DisplayName("a negative amount is rejected")
    void negativeAmountIsRejected() {
        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () -> Money.of("-1.00"));
        assertTrue(ex.getMessage().contains("negative"),
                () -> "message was: " + ex.getMessage());
    }

    @Test
    @DisplayName("adding two different currencies is rejected")
    void addingDifferentCurrenciesIsRejected() {
        Money usd = new Money(BigDecimal.ONE, Currency.getInstance("USD"));
        assertThrows(IllegalArgumentException.class, () -> Money.of("1.00").plus(usd));
    }

    @Nested
    @DisplayName("rounding")
    class Rounding {

        @Test
        @DisplayName("10.005 rounds half-up to 10.01")
        void roundsHalfUp() {
            assertEquals(new BigDecimal("10.01"), Money.of("10.005").amount());
        }

        @Test
        @DisplayName("15 % off 100.00 gives 85.00")
        void percentOff() {
            assertEquals(Money.of("85.00"), Money.of("100.00").percentOff(Percent.of(15)));
        }
    }
}