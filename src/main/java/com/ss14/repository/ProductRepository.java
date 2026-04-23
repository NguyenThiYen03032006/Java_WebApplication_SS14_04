package com.ss14.repository;
import com.ss14.model.Product;
import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;

@Repository
public class ProductRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public Product findByIdForUpdate(Long id) {
        return entityManager.find(Product.class, id, LockModeType.PESSIMISTIC_WRITE);
    }

    public void save(Product product) {
        if (product.getId() == null) {
            entityManager.persist(product);
        } else {
            entityManager.merge(product);
        }
    }
}
