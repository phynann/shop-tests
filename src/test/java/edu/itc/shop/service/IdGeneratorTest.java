package edu.itc.shop.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class IdGeneratorTest {

    @Test
    void createsEightCharacterBase36OrderIds() {
        assertThat(new IdGenerator().nextOrderId()).matches("ORD-[0-9A-Z]{8}");
    }
}
