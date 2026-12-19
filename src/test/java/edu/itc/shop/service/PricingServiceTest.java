package edu.itc.shop.service;

import java.util.List;

import edu.itc.shop.domain.Money;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("PricingService")
class PricingServiceTest {

    private static TaxTable taxTable;   // loaded once for the whole class
    private PricingService service;     // fresh for every test

    @BeforeAll
    static void loadTaxTable() {
        taxTable = TaxTable.load("eu-2026");
    }

    @BeforeEach
    void createService() {
        service = new PricingService(taxTable);
    }

    @AfterEach
    void dropService() {
        service = null;
    }

        @Test
    @DisplayName("gross(10.00, DE) adds 19 % VAT")
    void grossForGermany() {
        Money gross = service.gross(Money.of("10.00"), "DE");

        assertAll("gross",
                () -> assertEquals(Money.of("11.90").amount(), gross.amount()),
                () -> assertEquals(Money.EUR, gross.currency()),
                () -> assertEquals(3, service.breakdown(Money.of("10.00"), "DE").size()));
    }
        @Nested
    class WhenCountryIsUnknown {

        @Test
        @DisplayName("gross() throws and the message names the country")
        void grossThrowsForUnknownCountry() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> service.gross(Money.of("10.00"), "XX"));
            assertTrue(ex.getMessage().contains("XX"),
                    () -> "message was: " + ex.getMessage());
        }
    }
        @Test
    @DisplayName("breakdown(100.00, FR) has net, VAT 20 % and gross")
    void breakdownForFrance() {
        List<PriceLine> lines = service.breakdown(Money.of("100.00"), "FR");

        assertThat(lines)
                .extracting(PriceLine::label, PriceLine::amount)
                .containsExactly(
                        tuple("net", Money.of("100.00")),
                        tuple("VAT 20 %", Money.of("20.00")),
                        tuple("gross", Money.of("120.00")));
    }

    @Test
    @DisplayName("an empty country code adds no VAT")
    void emptyCountryAddsNoVat() {
        assertEquals(Money.of("10.00"), service.gross(Money.of("10.00"), ""));
    }

    @Test
    @DisplayName("discounted() enforces minimum 0.01 unless 100% off or net is 0.00")
    void discountedHandlesRoundingAndBoundaries() {
        assertEquals(Money.of("100.00"), service.discounted(Money.of("100.00"), edu.itc.shop.domain.Percent.of(0)));
        assertEquals(Money.of("0.01"), service.discounted(Money.of("0.01"), edu.itc.shop.domain.Percent.of(50)));
        assertEquals(Money.ZERO, service.discounted(Money.of("10.00"), edu.itc.shop.domain.Percent.of(100)));
        assertEquals(Money.ZERO, service.discounted(Money.ZERO, edu.itc.shop.domain.Percent.of(50)));
    }
}