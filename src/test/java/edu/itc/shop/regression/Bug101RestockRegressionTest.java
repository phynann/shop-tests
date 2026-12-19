package edu.itc.shop.regression;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import edu.itc.shop.domain.Product;
import edu.itc.shop.repository.ProductRepository;
import edu.itc.shop.service.InsufficientStockException;
import edu.itc.shop.service.PriceClient;
import edu.itc.shop.service.ProductService;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class Bug101RestockRegressionTest {

    private final ProductRepository repo = mock(ProductRepository.class);
    private final PriceClient prices = mock(PriceClient.class);
    private final ProductService service = new ProductService(
            repo, prices, Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC));

    /**
     * Bug #101: "Restocking with a negative delta larger than the stock leaves the stock negative."
     * Reported by support. Fixed in ProductService.restock by checking <= 0 on beforeLastUnit.
     */
    @Test
    void bug101_restockBelowZeroIsRejectedAndStockIsUnchanged() {
        Product p = new Product("KB-01", "Mechanical Keyboard", 4990, 5);
        when(repo.findById(1L)).thenReturn(Optional.of(p));

        assertThatThrownBy(() -> service.restock(1L, -6))
                .isInstanceOf(InsufficientStockException.class);
        assertThat(p.stock()).isEqualTo(5);
        verify(repo, never()).save(any());
    }
}
