package com.ss14.service;
import com.ss14.model.Order;
import com.ss14.model.Product;
import com.ss14.repository.OrderRepository;
import com.ss14.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Transactional
    public Order checkout(Long productId, Integer quantity) {
        Product product = productRepository.findByIdForUpdate(productId);
        if (product == null) {
            throw new RuntimeException("Product not found");
        }
        if (product.getStockQuantity() < quantity) {
            throw new RuntimeException("Not enough stock");
        }

        product.setStockQuantity(product.getStockQuantity() - quantity);
        productRepository.save(product);

        Order order = new Order();
        order.setProduct(product);
        order.setQuantity(quantity);
        order.setStatus("PENDING");
        order.setExpireTime(LocalDateTime.now().plusMinutes(15));

        orderRepository.save(order);
        return order;
    }

    @Transactional
    public void confirmPayment(Long orderId) {
        Order order = orderRepository.findById(orderId);
        if (order == null) {
            throw new RuntimeException("Order not found");
        }
        if (!"PENDING".equals(order.getStatus())) {
            throw new RuntimeException("Invalid order status");
        }
        order.setStatus("COMPLETED");
        orderRepository.save(order);
    }

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void releaseExpiredOrders() {
        LocalDateTime now = LocalDateTime.now();
        List<Order> expiredOrders = orderRepository.findExpiredOrders(now);

        for (Order order : expiredOrders) {
            try {
                Product product = productRepository.findByIdForUpdate(order.getProduct().getId());
                if (product != null) {
                    product.setStockQuantity(product.getStockQuantity() + order.getQuantity());
                    productRepository.save(product);
                }
                order.setStatus("CANCELLED");
                orderRepository.save(order);
            } catch (Exception e) {
            }
        }
    }
}