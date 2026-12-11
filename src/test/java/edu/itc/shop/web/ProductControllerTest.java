package edu.itc.shop.web;

import java.util.List;

import edu.itc.shop.service.ProductNotFoundException;
import edu.itc.shop.service.InsufficientStockException;
import edu.itc.shop.service.PriceUnavailableException;
import edu.itc.shop.service.ProductService;
import edu.itc.shop.security.JwtService;
import edu.itc.shop.security.SecurityConfig;
import edu.itc.shop.web.dto.ProductDto;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.dao.DataIntegrityViolationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@WebMvcTest(ProductController.class)
@Import(SecurityConfig.class)
class ProductControllerTest {

    @Autowired
    MockMvcTester mvc;

    @MockitoBean
    ProductService service;

    @MockitoBean
    JwtService jwt;

    @Test
    @WithMockUser
    void listReturnsProducts() {
        given(service.search(null)).willReturn(List.of(
                new ProductDto(1L, "KB-01", "Mechanical Keyboard", 4990, 5)));

        assertThat(mvc.get().uri("/api/products"))
                .hasStatusOk()
                .hasContentType(MediaType.APPLICATION_JSON)
                .bodyJson().extractingPath("$[0].name").isEqualTo("Mechanical Keyboard");
    }

    @Test
    @WithMockUser
    void missingProductReturnsProblemDetail() {
        given(service.get(999L)).willThrow(new ProductNotFoundException(999L));

        assertThat(mvc.get().uri("/api/products/999"))
                .hasStatus(HttpStatus.NOT_FOUND)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson().extractingPath("$.detail").isEqualTo("Product 999 not found");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createWithBlankNameIsBadRequestWithoutCallingService() {
        assertThat(mvc.perform(MockMvcRequestBuilders.post("/api/products")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sku": "KB-01", "name": ""}
                                """)))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson().extractingPath("$.errors[0].field").isEqualTo("name");
        then(service).shouldHaveNoInteractions();
    }

    @Test
    @WithMockUser
    void plainUserCannotCreateProduct() {
        assertThat(mvc.perform(MockMvcRequestBuilders.post("/api/products")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sku": "KB-01", "name": "Keyboard"}
                                """)))
                .hasStatus(HttpStatus.FORBIDDEN);
        verify(service, never()).create(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void requestWithoutUserIsUnauthorized() {
        assertThat(mvc.get().uri("/api/products"))
                .hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void insufficientStockReturnsConflictProblem() {
        given(service.restock(1L, -5)).willThrow(new InsufficientStockException(1L, 2, 5));

        assertThat(mvc.perform(MockMvcRequestBuilders.patch("/api/products/1/stock?delta=-5")
                        .with(csrf())))
                .hasStatus(HttpStatus.CONFLICT)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void unavailablePriceReturnsServiceUnavailableProblem() {
        given(service.create(org.mockito.ArgumentMatchers.any()))
                .willThrow(new PriceUnavailableException("The price API is unavailable"));

        assertThat(mvc.perform(MockMvcRequestBuilders.post("/api/products")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sku": "KB-01", "name": "Keyboard"}
                                """)))
                .hasStatus(HttpStatus.SERVICE_UNAVAILABLE)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void duplicateSkuReturnsConflictProblem() {
        given(service.create(org.mockito.ArgumentMatchers.any()))
                .willThrow(new DataIntegrityViolationException("duplicate"));

        assertThat(mvc.perform(MockMvcRequestBuilders.post("/api/products")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sku": "KB-01", "name": "Keyboard"}
                                """)))
                .hasStatus(HttpStatus.CONFLICT)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
    }
}
