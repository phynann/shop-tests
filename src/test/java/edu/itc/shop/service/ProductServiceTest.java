package edu.itc.shop.service;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import edu.itc.shop.domain.Money;
import edu.itc.shop.domain.Product;
import edu.itc.shop.repository.ProductRepository;
import edu.itc.shop.testing.ProductBuilder;
import edu.itc.shop.testing.Products;
import edu.itc.shop.web.dto.CreateProduct;
import edu.itc.shop.web.dto.ProductDto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    ProductRepository repo;

    @Mock
    PriceClient prices;

    @Captor
    ArgumentCaptor<Product> savedProduct;

    final Clock clock = Clock.fixed(Instant.parse("2026-09-25T10:00:00Z"), ZoneOffset.UTC);

    ProductService service;

    @BeforeEach
    void setUp() {
        service = new ProductService(repo, prices, clock);
    }

    @Test
    void createFetchesThePriceThenSavesTheProduct() {
        when(prices.currentPrice("KB-01")).thenReturn(Money.of("49.90"));
        when(repo.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductDto dto = service.create(new CreateProduct("KB-01", "Mechanical Keyboard"));

        assertThat(dto.sku()).isEqualTo("KB-01");
        assertThat(dto.priceCents()).isEqualTo(4990);

        verify(repo).save(savedProduct.capture());
        assertThat(savedProduct.getValue().sku()).isEqualTo("KB-01");
        assertThat(savedProduct.getValue().priceCents()).isEqualTo(4990);
        assertThat(savedProduct.getValue().createdAt()).isEqualTo(clock.instant());

        InOrder inOrder = inOrder(prices, repo);
        inOrder.verify(prices).currentPrice("KB-01");
        inOrder.verify(repo).save(any(Product.class));
    }

    @Test
    void createDoesNotSaveWhenThePriceApiIsDown() {
        when(prices.currentPrice("KB-01"))
                .thenThrow(new PriceUnavailableException("503"));

        assertThatThrownBy(() -> service.create(new CreateProduct("KB-01", "Mechanical Keyboard")))
                .isInstanceOf(PriceUnavailableException.class)
                .hasMessage("503");

        verify(repo, never()).save(any(Product.class));
    }

    @Test
    void getReturnsExistingProduct() {
        Product keyboard = Products.keyboard();
        when(repo.findById(1L)).thenReturn(Optional.of(keyboard));

        ProductDto dto = service.get(1L);

        assertThat(dto.sku()).isEqualTo("KB-01");
        assertThat(dto.name()).isEqualTo("Mechanical Keyboard");
        assertThat(dto.priceCents()).isEqualTo(4990);
    }

    @Test
    void getReturnsNotFound() {
        when(repo.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(42L))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessage("Product 42 not found");
    }

    @Test
    void restockReducesStock() {
        Product keyboard = ProductBuilder.aProduct()
                .withSku("KB-01")
                .withName("Mechanical Keyboard")
                .withPriceCents(4990)
                .withStock(5)
                .build();
        when(repo.findById(1L)).thenReturn(Optional.of(keyboard));
        when(repo.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductDto dto = service.restock(1L, -2);

        assertThat(dto.stock()).isEqualTo(3);
        verify(repo).save(savedProduct.capture());
        assertThat(savedProduct.getValue().stock()).isEqualTo(3);
    }

    @Test
    void restockRejectsShortage() {
        Product keyboard = ProductBuilder.aProduct()
                .withSku("KB-01")
                .withName("Mechanical Keyboard")
                .withPriceCents(4990)
                .withStock(5)
                .build();
        when(repo.findById(1L)).thenReturn(Optional.of(keyboard));

        assertThatThrownBy(() -> service.restock(1L, -10))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessage("Product 1 has 5 in stock, cannot remove 10");

        verifyNoInteractions(prices);
    }

    @Test
    void restockAllowsRemovingAllStockButRejectsRemovingMore() {
        Product keyboard = ProductBuilder.aProduct()
                .withSku("KB-01")
                .withName("Mechanical Keyboard")
                .withPriceCents(4990)
                .withStock(5)
                .build();
        when(repo.findById(1L)).thenReturn(Optional.of(keyboard));
        when(repo.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThat(service.restock(1L, -2).stock()).isEqualTo(3);
        assertThat(service.restock(1L, -3).stock()).isZero();
        assertThatThrownBy(() -> service.restock(1L, -2))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessage("Product 1 has 0 in stock, cannot remove 2");
    }

    @Test
    void restockRejectsMissingProduct() {
        when(repo.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.restock(999L, 1))
                .isInstanceOf(ProductNotFoundException.class);
    }
}
