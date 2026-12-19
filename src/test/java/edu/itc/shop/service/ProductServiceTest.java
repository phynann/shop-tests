package edu.itc.shop.service;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import edu.itc.shop.domain.Money;
import edu.itc.shop.domain.Product;
import edu.itc.shop.repository.ProductRepository;
import edu.itc.shop.web.dto.CreateProduct;
import edu.itc.shop.web.dto.ProductDto;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class ProductServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");

    private final ProductRepository repo = mock(ProductRepository.class);
    private final PriceClient prices = mock(PriceClient.class);
    private final ProductService service = new ProductService(
            repo, prices, Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void createsProductAtCurrentPriceAndTime() {
        given(prices.currentPrice("KB-01")).willReturn(Money.of("49.90"));
        given(repo.save(any(Product.class))).willAnswer(invocation -> invocation.getArgument(0));

        ProductDto created = service.create(new CreateProduct("KB-01", "Keyboard"));

        assertThat(created.sku()).isEqualTo("KB-01");
        assertThat(created.priceCents()).isEqualTo(4990);
        verify(prices).currentPrice("KB-01");
        org.mockito.ArgumentCaptor<Product> product = org.mockito.ArgumentCaptor.forClass(Product.class);
        verify(repo).save(product.capture());
        assertThat(product.getValue().createdAt()).isEqualTo(NOW);
    }

    @Test
    void getsProductOrThrowsNotFound() {
        given(repo.findById(1L)).willReturn(Optional.of(new Product("KB-01", "Keyboard", 4990)));
        given(repo.findById(999L)).willReturn(Optional.empty());

        assertThat(service.get(1L).sku()).isEqualTo("KB-01");
        assertThatThrownBy(() -> service.get(999L)).isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void searchesAllOrByName() {
        Product keyboard = new Product("KB-01", "Keyboard", 4990);
        given(repo.findAll()).willReturn(List.of(keyboard));
        given(repo.findByNameContainingIgnoreCase("key")).willReturn(List.of(keyboard));

        assertThat(service.search(null)).hasSize(1);
        assertThat(service.search("  ")).hasSize(1);
        assertThat(service.search("key")).extracting(ProductDto::sku).containsExactly("KB-01");
    }

    @Test
    void restocksAndRejectsShortageOrMissingProduct() {
        Product keyboard = new Product("KB-01", "Keyboard", 4990, 5);
        given(repo.findById(1L)).willReturn(Optional.of(keyboard));
        given(repo.findById(999L)).willReturn(Optional.empty());
        given(repo.save(any(Product.class))).willAnswer(invocation -> invocation.getArgument(0));

        assertThat(service.restock(1L, -2).stock()).isEqualTo(3);
        assertThat(service.restock(1L, -3).stock()).isZero();
        assertThatThrownBy(() -> service.restock(1L, -2))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessage("Product 1 has 0 in stock, cannot remove 2");
        assertThatThrownBy(() -> service.restock(999L, 1))
                .isInstanceOf(ProductNotFoundException.class);
    }
}
