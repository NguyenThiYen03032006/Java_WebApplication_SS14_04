package com.ss14.repository;
import com.ss14.model.Order;
import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class OrderRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public Order findById(Long id) {
        return entityManager.find(Order.class, id);
    }

    public void save(Order order) {
        if (order.getId() == null) {
            entityManager.persist(order);
        } else {
            entityManager.merge(order);
        }
    }

    public List<Order> findExpiredOrders(LocalDateTime now) {
        return entityManager.createQuery("SELECT o FROM Order o WHERE o.status = 'PENDING' AND o.expireTime < :now", Order.class)
                .setParameter("now", now)
                .getResultList();
    }
}
