package edu.itc.shop.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OrderStatusTest {

    @Test
    void onlyNewOrdersAreEditable() {
        assertThat(OrderStatus.NEW.isEditable()).isTrue();
        assertThat(OrderStatus.PAID.isEditable()).isFalse();
        assertThat(OrderStatus.SHIPPED.isEditable()).isFalse();
        assertThat(OrderStatus.CANCELLED.isEditable()).isFalse();
    }
}
