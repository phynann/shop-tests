package edu.itc.shop.regression;

import edu.itc.shop.domain.Money;
import edu.itc.shop.domain.Percent;
import edu.itc.shop.service.PricingService;
import edu.itc.shop.service.TaxTable;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class Bug103DiscountRegressionTest {

    private final PricingService service = new PricingService(TaxTable.load("eu-2026"));

    /**
     * Bug #103: "A 33 % discount on 10.00 shows 6.69 in the cart but 6.70 on the invoice."
     * Reported by support. Fixed in PricingService.discounted by using RoundingMode.HALF_UP like Money.
     */
    @Test
    void bug103_discountedUsesHalfUpRoundingLikeMoney() {
        Money price = Money.of("1.50");
        Percent discount = Percent.of(33);

        // 1.50 * 0.67 = 1.005 -> HALF_EVEN rounds to 1.00, while Money.percentOff (HALF_UP) rounds to 1.01
        Money cartPrice = service.discounted(price, discount);
        Money invoicePrice = price.percentOff(discount);

        assertThat(cartPrice).isEqualTo(Money.of("1.01"));
        assertThat(cartPrice).isEqualTo(invoicePrice);
        assertThat(service.discounted(Money.of("10.00"), discount))
                .isEqualTo(Money.of("10.00").percentOff(discount));
    }
}
