package edu.itc.shop.web;

import java.util.Optional;

import edu.itc.shop.domain.Product;
import edu.itc.shop.repository.ProductRepository;
import edu.itc.shop.util.MoneyFormatter;

import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

class ProductPageControllerTest {

    private final ProductRepository products = mock(ProductRepository.class);
    private final MoneyFormatter formatter = mock(MoneyFormatter.class);
    private final ProductPageController controller = new ProductPageController(products, formatter);

    @Test
    void rendersProductDetails() {
        given(products.findBySku("KB-01"))
                .willReturn(Optional.of(new Product("KB-01", "Keyboard", 4990, 5)));
        given(formatter.format(org.mockito.ArgumentMatchers.any())).willReturn("49,90 €");
        ExtendedModelMap model = new ExtendedModelMap();

        assertThat(controller.product("KB-01", model)).isEqualTo("product");
        assertThat(model).containsEntry("sku", "KB-01")
                .containsEntry("name", "Keyboard")
                .containsEntry("price", "49,90 €")
                .containsEntry("stock", 5);
    }

    @Test
    void unknownSkuReturnsNotFound() {
        given(products.findBySku("missing")).willReturn(Optional.empty());

        assertThatThrownBy(() -> controller.product("missing", new ExtendedModelMap()))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("No product with SKU missing");
    }
}
