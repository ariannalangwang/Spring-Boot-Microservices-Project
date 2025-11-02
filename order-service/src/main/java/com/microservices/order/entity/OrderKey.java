package com.microservices.order.entity;

import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyClass;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;

import java.io.Serializable;
import java.util.Objects;

@PrimaryKeyClass
public class OrderKey implements Serializable {

    @PrimaryKeyColumn(name = "user_id", type = PrimaryKeyType.PARTITIONED, ordinal = 0)
    private Long userId;

    @PrimaryKeyColumn(name = "id", type = PrimaryKeyType.CLUSTERED, ordinal = 1)
    private String id;

    public OrderKey() {}

    public OrderKey(Long userId, String id) {
        this.userId = userId;
        this.id = id;
    }

    public Long getUserId() { return userId; }
    public String getId() { return id; }
    public void setUserId(Long userId) { this.userId = userId; }
    public void setId(String id) { this.id = id; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrderKey)) return false;
        OrderKey that = (OrderKey) o;
        return Objects.equals(userId, that.userId) &&
                Objects.equals(id, that.id);
    }
    @Override public int hashCode() { return Objects.hash(userId, id); }

    @Override public String toString() {
        return "OrderKey{userId=" + userId + ", id=" + id + '}';
    }
}