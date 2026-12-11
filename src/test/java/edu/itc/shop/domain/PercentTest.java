package edu.itc.shop.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PercentTest {

    @Test
    void acceptsInclusiveBoundaries() {
        assertThat(Percent.of(0).value()).isZero();
        assertThat(Percent.of(100).value()).isEqualTo(100);
    }

    @Test
    void rejectsValuesOutsideRange() {
        assertThatThrownBy(() -> Percent.of(-1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Percent.of(101)).isInstanceOf(IllegalArgumentException.class);
    }
}
