package com.example.bai2ss14;

import com.example.bai2ss14.entity.CustomerOrder;
import com.example.bai2ss14.entity.OrderStatus;
import com.example.bai2ss14.entity.Product;
import com.example.bai2ss14.repository.CustomerOrderRepository;
import com.example.bai2ss14.repository.ProductRepository;
import com.example.bai2ss14.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class OrderServiceIntegrationTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private CustomerOrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void cleanUp() {
        orderRepository.deleteAll();
        productRepository.deleteAll();
    }

    @Test
    void cancelOrderShouldMarkOrderCancelledAndRestoreStock() {
        Product product = productRepository.save(new Product("Keyboard", 10));
        CustomerOrder order = orderRepository.save(new CustomerOrder(product.getId(), 3, OrderStatus.PENDING));

        orderService.cancelOrder(order.getId());

        Product updatedProduct = productRepository.findById(product.getId()).orElseThrow();
        CustomerOrder updatedOrder = orderRepository.findById(order.getId()).orElseThrow();

        assertEquals(OrderStatus.CANCELLED, updatedOrder.getStatus());
        assertEquals(13, updatedProduct.getStock());
    }

    @Test
    void cancelOrderShouldThrowFriendlyErrorWhenOrderDoesNotExist() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> orderService.cancelOrder(999L)
        );

        assertEquals("Đơn hàng không tồn tại.", exception.getMessage());
    }

    @Test
    void cancelOrderShouldRollbackWhenRestockingFails() {
        CustomerOrder order = orderRepository.save(new CustomerOrder(null, 2, OrderStatus.PENDING));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> orderService.cancelOrder(order.getId())
        );

        CustomerOrder reloadedOrder = orderRepository.findById(order.getId()).orElseThrow();

        assertEquals("Đơn hàng không có sản phẩm để hoàn kho.", exception.getMessage());
        assertEquals(OrderStatus.PENDING, reloadedOrder.getStatus());
    }
}
