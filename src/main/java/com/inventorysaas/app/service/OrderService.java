package com.inventorysaas.app.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.inventorysaas.app.entity.Order;
import com.inventorysaas.app.entity.OrderItem;
import com.inventorysaas.app.entity.Product;
import com.inventorysaas.app.entity.User;
import com.inventorysaas.app.exception.ForbiddenException;
import com.inventorysaas.app.exception.ResourceNotFoundException;
import com.inventorysaas.app.repository.OrderRepository;
import com.inventorysaas.app.repository.ProductRepository;
import com.inventorysaas.app.repository.UserRepository;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationService notificationService;

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // body: {
    //   "customerName": "...", "customerEmail": "...",
    //   "items": [ { "barcode": "...", "quantity": 500 }, ... ]
    // }
    @SuppressWarnings("unchecked")
    public Order placeBulkOrder(Map<String, Object> body) {
        String customerName = (String) body.get("customerName");
        String customerEmail = (String) body.get("customerEmail");
        List<Map<String, Object>> itemsInput = (List<Map<String, Object>>) body.get("items");

        if (customerEmail == null || itemsInput == null || itemsInput.isEmpty()) {
            throw new IllegalArgumentException("customerEmail and at least one item are required");
        }

        User user = findOrCreateUser(customerName, customerEmail);

        Order order = new Order();
        order.setUser(user);
        order.setOrderType("bulk");
        order.setStatus("pending");

        List<OrderItem> items = new ArrayList<>();
        for (Map<String, Object> itemInput : itemsInput) {
            String barcode = (String) itemInput.get("barcode");
            Object qtyObj = itemInput.get("quantity");
            if (barcode == null || qtyObj == null) {
                throw new IllegalArgumentException("Each item needs a barcode and quantity");
            }
            Product product = productRepository.findByBarcode(barcode)
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found for barcode: " + barcode));

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(product);
            item.setQuantity(Integer.parseInt(qtyObj.toString()));
            items.add(item);
        }
        order.setItems(items);

        return orderRepository.save(order);
    }

    public Order updateStatus(Long orderId, String status, Long actingUserId) {
        requireAdmin(actingUserId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        order.setStatus(status);
        Order saved = orderRepository.save(order);

        for (OrderItem item : saved.getItems()) {
            notificationService.log(item.getProduct(), "order_update",
                    "Order #" + saved.getOrderId() + " status changed to " + status
                            + " (" + item.getQuantity() + "x " + item.getProduct().getName() + ")");
        }

        return saved;
    }

    private void requireAdmin(Long actingUserId) {
        if (actingUserId == null) {
            throw new ForbiddenException("You must be signed in as an admin to do this.");
        }
        User actingUser = userRepository.findById(actingUserId)
                .orElseThrow(() -> new ForbiddenException("You must be signed in as an admin to do this."));
        if (!"admin".equals(actingUser.getRole())) {
            throw new ForbiddenException("Only admins can approve or update order status.");
        }
    }

    private User findOrCreateUser(String name, String email) {
        return userRepository.findByEmail(email).orElseGet(() -> {
            User newUser = new User();
            newUser.setName(name != null ? name : email);
            newUser.setEmail(email);
            newUser.setRole("consumer");
            // No login flow yet — placeholder so the NOT NULL password_hash column doesn't reject the insert.
            newUser.setPasswordHash("UNSET");
            return userRepository.save(newUser);
        });
    }
}