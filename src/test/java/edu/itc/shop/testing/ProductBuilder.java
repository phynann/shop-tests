package edu.itc.shop.testing;

import edu.itc.shop.domain.Product;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Test data builder for {@link Product}.
 * Each {@code aProduct()} gets a unique default SKU so tests never clash on the unique SKU column.
 */
public class ProductBuilder {

    private static final AtomicLong SKU_SEQ = new AtomicLong(0);

    private String sku = "SKU-" + SKU_SEQ.incrementAndGet();
    private String name = "Product";
    private int priceCents = 1000;
    private int stock = 0;

    private ProductBuilder() {
    }

    public static ProductBuilder aProduct() {
        return new ProductBuilder();
    }

    public ProductBuilder withSku(String sku) {
        this.sku = sku;
        return this;
    }

    public ProductBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public ProductBuilder withPriceCents(int priceCents) {
        this.priceCents = priceCents;
        return this;
    }

    public ProductBuilder withStock(int stock) {
        this.stock = stock;
        return this;
    }

    public Product build() {
        return new Product(sku, name, priceCents, stock);
    }
}