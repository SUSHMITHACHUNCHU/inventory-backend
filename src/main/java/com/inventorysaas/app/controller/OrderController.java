package com.inventorysaas.app.controller;

import com.inventorysaas.app.entity.Order;
import com.inventorysaas.app.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    // GET all orders (order history)
    @GetMapping
    public List<Order> getAllOrders() {
        return orderService.getAllOrders();
    }

    // POST place a bulk order
    // body: { "customerName": "...", "customerEmail": "...", "items": [{ "barcode": "...", "quantity": 500 }] }
    @PostMapping
    public ResponseEntity<Order> placeBulkOrder(@RequestBody Map<String, Object> body) {
        return ResponseEntity.status(201).body(orderService.placeBulkOrder(body));
    }

    // PUT update order status (pending -> approved -> shipped -> delivered / cancelled)
    // Only admins can do this. body: { "status": "approved", "userId": 3 }
    @PutMapping("/{id}/status")
    public Order updateStatus(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        String status = (String) body.get("status");
        Long userId = body.get("userId") != null ? Long.valueOf(body.get("userId").toString()) : null;
        return orderService.updateStatus(id, status, userId);
    }
}
