package edu.itc.shop.regression;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import edu.itc.shop.domain.Product;
import edu.itc.shop.repository.ProductRepository;
import edu.itc.shop.service.PriceClient;
import edu.itc.shop.service.ProductService;
import edu.itc.shop.web.dto.ProductDto;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class Bug102SearchRegressionTest {

    private final ProductRepository repo = mock(ProductRepository.class);
    private final PriceClient prices = mock(PriceClient.class);
    private final ProductService service = new ProductService(
            repo, prices, Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC));

    /**
     * Bug #102: "Searching 'keyboard ' with a trailing space returns nothing, although the product exists."
     * Reported by support. Fixed in ProductService.search by trimming the query string.
     */
    @Test
    void bug102_searchTrimsLeadingAndTrailingWhitespace() {
        Product keyboard = new Product("KB-01", "Mechanical Keyboard", 4990, 5);
        when(repo.findByNameContainingIgnoreCase("keyboard")).thenReturn(List.of(keyboard));

        List<ProductDto> found = service.search("keyboard ");

        assertThat(found).extracting(ProductDto::sku).containsExactly("KB-01");
        verify(repo).findByNameContainingIgnoreCase("keyboard");
    }
}
