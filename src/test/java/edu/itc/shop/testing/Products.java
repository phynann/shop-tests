package edu.itc.shop.testing;

import edu.itc.shop.domain.Product;

/** Object mother: ready-made products for tests. */
public class Products {

    public static Product keyboard() {
        return ProductBuilder.aProduct()
                .withSku("KB-01")
                .withName("Mechanical Keyboard")
                .withPriceCents(4990)
                .withStock(10)
                .build();
    }

    public static Product soldOutMouse() {
        return ProductBuilder.aProduct()
                .withSku("MO-02")
                .withName("Gaming Mouse")
                .withPriceCents(1990)
                .withStock(0)
                .build();
    }
}