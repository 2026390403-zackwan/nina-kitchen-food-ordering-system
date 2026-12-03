package com.foodorder.model;

import java.math.BigDecimal;

/** Session-scoped cart line (not persisted; becomes ORDER_ITEM at checkout). */
public class CartItem {
    private final Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public BigDecimal getSubtotal() {
        return product.getCurrentUnitPrice().multiply(BigDecimal.valueOf(quantity));
    }
}
