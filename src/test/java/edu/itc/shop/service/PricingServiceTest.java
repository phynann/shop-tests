package edu.itc.shop.service;

import java.util.Map;

import edu.itc.shop.domain.Money;
import edu.itc.shop.domain.Percent;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PricingServiceTest {

    private final PricingService pricing = new PricingService(new TaxTable("test", Map.of("DE", 19)));

    @Test
    void calculatesGrossAndBreakdown() {
        Money net = Money.of("10.00");

        assertThat(pricing.gross(net, "DE")).isEqualTo(Money.of("11.90"));
        assertThat(pricing.gross(net, "")).isEqualTo(net);
        assertThat(pricing.breakdown(net, "DE"))
                .extracting(PriceLine::label)
                .containsExactly("net", "VAT 19 %", "gross");
        assertThat(pricing.breakdown(net, "DE").get(1).amount()).isEqualTo(Money.of("1.90"));
        assertThatThrownBy(() -> pricing.gross(net, "XX"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void discountsRespectZeroHundredAndOneCentFloor() {
        assertThat(pricing.discounted(Money.of("10.00"), Percent.of(0))).isEqualTo(Money.of("10.00"));
        assertThat(pricing.discounted(Money.of("10.00"), Percent.of(100))).isEqualTo(Money.ZERO);
        assertThat(pricing.discounted(Money.of("0.01"), Percent.of(50))).isEqualTo(Money.of("0.01"));
    }
}
