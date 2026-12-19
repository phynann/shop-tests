package edu.itc.shop.domain;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductTest {

    @Test
    void validatesRequiredValuesAndNonNegativeNumbers() {
        assertThatThrownBy(() -> new Product("", "Keyboard", 10))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Product("KB-01", " ", 10))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Product("KB-01", "Keyboard", -1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Product("KB-01", "Keyboard", 10, -1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void recordsCreationTimeAndChangesStock() {
        Product product = new Product("KB-01", "Keyboard", 0);
        Instant createdAt = Instant.parse("2026-01-01T00:00:00Z");
        product.created(createdAt);
        product.changeStock(5);
        product.changeStock(-2);

        assertThat(product.id()).isNull();
        assertThat(product.priceCents()).isZero();
        assertThat(product.createdAt()).isEqualTo(createdAt);
        assertThat(product.stock()).isEqualTo(3);
    }
}
