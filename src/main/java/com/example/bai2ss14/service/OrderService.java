package com.example.bai2ss14.service;

import com.example.bai2ss14.entity.CustomerOrder;
import com.example.bai2ss14.entity.OrderStatus;
import com.example.bai2ss14.entity.Product;
import com.example.bai2ss14.repository.CustomerOrderRepository;
import com.example.bai2ss14.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final CustomerOrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderService(CustomerOrderRepository orderRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public void cancelOrder(Long orderId) {
        CustomerOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Đơn hàng không tồn tại."));

        if (order.getStatus() == OrderStatus.CANCELLED) {
            return;
        }

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.saveAndFlush(order);

        Product product = findProductForRestock(order);
        product.setStock(product.getStock() + order.getQuantity());
        productRepository.save(product);
    }

    private Product findProductForRestock(CustomerOrder order) {
        if (order.getProductId() == null) {
            throw new IllegalStateException("Đơn hàng không có sản phẩm để hoàn kho.");
        }

        return productRepository.findById(order.getProductId())
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy sản phẩm để hoàn kho."));
    }
}
