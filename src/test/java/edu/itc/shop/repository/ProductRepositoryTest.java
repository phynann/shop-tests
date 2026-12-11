package edu.itc.shop.repository;

import jakarta.persistence.PersistenceException;

import edu.itc.shop.domain.Product;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("test")
class ProductRepositoryTest {

    @Autowired
    TestEntityManager em;

    @Autowired
    ProductRepository repo;

    @Test
    void findsByNameIgnoringCaseAndSku() {
        em.persist(new Product("KB-01", "Mechanical Keyboard", 4990, 5));
        em.persist(new Product("MS-01", "Mouse", 1990, 0));
        em.flush();
        em.clear();

        assertThat(repo.findByNameContainingIgnoreCase("KEYBOARD"))
                .extracting(Product::sku)
                .containsExactly("KB-01");
        assertThat(repo.findBySku("nope")).isEmpty();
    }

    @Test
    void duplicateSkuViolatesUniqueConstraint() {
        em.persistAndFlush(new Product("KB-01", "Mechanical Keyboard", 4990));

        assertThatThrownBy(() -> em.persistAndFlush(new Product("KB-01", "Another Keyboard", 5990)))
                .isInstanceOf(PersistenceException.class);
    }
}
