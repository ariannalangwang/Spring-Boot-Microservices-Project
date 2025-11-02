package com.microservices.order.entity;

import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

@Table("orders_by_user_id")
public class Order {

    @PrimaryKey
    private OrderKey orderKey;

    @Column("sku_code")
    private String skuCode;

    @Column("price")
    private BigDecimal price;

    @Column("quantity")
    private Integer quantity;

    @Column("order_time")
    private Instant orderTime;

    public Order() {}

    public Order(String id, String skuCode, BigDecimal price, Integer quantity,
                 Long userId, Instant orderTime) {
        this.skuCode = skuCode;
        this.price = price;
        this.quantity = quantity;
        this.orderKey = new OrderKey(userId, id);
        setOrderTime(orderTime);
    }

    public String getId() { return orderKey != null ? orderKey.getId() : null; }
    public String getSkuCode() { return skuCode; }
    public BigDecimal getPrice() { return price; }
    public Integer getQuantity() { return quantity; }
    public OrderKey getOrderKey() { return orderKey; }

    // convenience accessors
    public Long getUserId() { return orderKey != null ? orderKey.getUserId() : null; }
    public Instant getOrderTime() { return orderTime; }

    public void setId(String id) {
        if (this.orderKey == null) this.orderKey = new OrderKey();
        this.orderKey.setId(id);
    }
    public void setSkuCode(String skuCode) { this.skuCode = skuCode; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public void setOrderKey(OrderKey orderKey) { this.orderKey = orderKey; }
    public void setUserId(Long userId) {
        if (this.orderKey == null) this.orderKey = new OrderKey();
        this.orderKey.setUserId(userId);
    }
    public void setOrderTime(Instant orderTime) { this.orderTime = orderTime; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Order)) return false;
        Order that = (Order) o;
        return Objects.equals(orderKey, that.orderKey) &&
                Objects.equals(skuCode, that.skuCode) &&
                Objects.equals(price, that.price) &&
                Objects.equals(quantity, that.quantity) &&
                Objects.equals(orderTime, that.orderTime);
    }
    @Override public int hashCode() { return Objects.hash(orderKey, skuCode, price, quantity, orderTime); }
    @Override public String toString() {
        return "Order{orderKey=" + orderKey +
                ", skuCode='" + skuCode + '\'' + ", price=" + price +
                ", quantity=" + quantity + ", orderTime=" + orderTime + '}';
    }
}