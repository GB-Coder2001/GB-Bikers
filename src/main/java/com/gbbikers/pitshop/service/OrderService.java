package com.gbbikers.pitshop.service;

import com.gbbikers.pitshop.dto.OrderItemRequest;
import com.gbbikers.pitshop.dto.OrderRequest;
import com.gbbikers.pitshop.entity.*;
import com.gbbikers.pitshop.repository.OrderRepository;
import com.gbbikers.pitshop.repository.PaymentTransactionRepository;
import com.gbbikers.pitshop.repository.ProductRepository;
import com.gbbikers.pitshop.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;

    @Transactional
    public Order placeOrder(Long userId, OrderRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        if (req.getItems() == null || req.getItems().isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }

        PaymentMethod method;
        try {
            method = PaymentMethod.valueOf(
                    (req.getPaymentMethod() == null ? "COD" : req.getPaymentMethod()).toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid payment method. Use UPI, CARD or COD");
        }

        // Basic dummy-payment validation
        if (method == PaymentMethod.UPI) {
            if (req.getUpiId() == null || !req.getUpiId().contains("@") || req.getUpiId().length() < 4) {
                throw new IllegalArgumentException("Enter a valid UPI ID, e.g. name@bank");
            }
        } else if (method == PaymentMethod.CARD) {
            String num = req.getCardNumber() == null ? "" : req.getCardNumber().replaceAll("\\s", "");
            if (num.length() < 12) {
                throw new IllegalArgumentException("Enter a valid card number");
            }
        }

        Order order = Order.builder()
                .orderNumber("GB" + System.currentTimeMillis())
                .user(user)
                .status(OrderStatus.PENDING)
                .shippingAddress(req.getShippingAddress())
                .paymentMethod(method.name())
                .totalAmount(BigDecimal.ZERO)
                .build();

        List<OrderItem> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (OrderItemRequest itemReq : req.getItems()) {
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new EntityNotFoundException("Product not found: " + itemReq.getProductId()));

            if (!Boolean.TRUE.equals(product.getInStock()) || product.getStockQuantity() < itemReq.getQuantity()) {
                throw new IllegalStateException("Product out of stock: " + product.getName());
            }

            BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            total = total.add(lineTotal);

            OrderItem item = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantity(itemReq.getQuantity())
                    .unitPrice(product.getPrice())
                    .totalPrice(lineTotal)
                    .build();
            items.add(item);

            product.setStockQuantity(product.getStockQuantity() - itemReq.getQuantity());
            if (product.getStockQuantity() <= 0) product.setInStock(false);
            productRepository.save(product);
        }

        order.setItems(items);
        order.setTotalAmount(total);
        order.setStatus(OrderStatus.CONFIRMED);
        order = orderRepository.save(order);

        PaymentTransaction txn = PaymentTransaction.builder()
                .order(order)
                .txnId(method.name() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .method(method)
                .amount(total)
                .status(PaymentStatus.SUCCESS)
                .build();
        paymentTransactionRepository.save(txn);

        return order;
    }

    public List<Order> findByUser(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<Order> findAll() {
        return orderRepository.findAll();
    }

    public Order findById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Order not found: " + id));
    }

    @Transactional
    public Order updateStatus(Long id, OrderStatus status) {
        Order order = findById(id);
        order.setStatus(status);
        return orderRepository.save(order);
    }
}
