package edu.itc.shop.repository;

import java.util.List;

import edu.itc.shop.domain.Product;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers(disabledWithoutDocker = true)
class ProductRepositoryPostgresIT {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine");

    @Autowired
    ProductRepository repo;

    @Test
    void derivedQueryRunsOnRealPostgres() {
        repo.save(new Product("KB-01", "Mechanical Keyboard", 4990, 5));
        repo.save(new Product("MS-01", "Mouse", 1990));

        assertThat(repo.findByNameContainingIgnoreCase("KEYBOARD"))
                .extracting(Product::sku)
                .containsExactly("KB-01");
    }

    @Test
    void nativeIlikeQueryRunsOnPostgres() {
        repo.save(new Product("KB-01", "Mechanical Keyboard", 4990, 5));
        repo.save(new Product("MS-01", "Mouse", 1990));

        List<Product> products = repo.searchByPattern("%keyboard%");

        assertThat(products).extracting(Product::sku).containsExactly("KB-01");
    }
}
