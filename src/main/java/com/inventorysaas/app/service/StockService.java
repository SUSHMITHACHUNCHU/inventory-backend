package com.inventorysaas.app.service;
 
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.inventorysaas.app.entity.Product;
import com.inventorysaas.app.entity.Stock;
import com.inventorysaas.app.entity.User;
import com.inventorysaas.app.exception.ForbiddenException;
import com.inventorysaas.app.exception.ResourceNotFoundException;
import com.inventorysaas.app.repository.ProductRepository;
import com.inventorysaas.app.repository.StockRepository;
import com.inventorysaas.app.repository.UserRepository;
 
@Service
public class StockService {
 
    @Autowired
    private ProductRepository productRepository;
 
    @Autowired
    private StockRepository stockRepository;

    @Autowired
    private UserRepository userRepository;
 
    @Autowired
    private EmailService emailService;
 
    @Autowired
    private NotificationService notificationService;
 
    @Value("${app.low-stock-threshold:10}")
    private int lowStockThreshold;
 
    // body: { "barcode": "...", "action": "in" | "out", "quantity": 5, "userId": 3 }
    // Only admins can adjust stock.
    public Map<String, Object> scanStock(Map<String, Object> body) {
        Object userIdObj = body.get("userId");
        Long actingUserId = userIdObj != null ? Long.valueOf(userIdObj.toString()) : null;
        requireAdmin(actingUserId);

        String barcode = (String) body.get("barcode");
        String action = (String) body.get("action");
        Object qtyObj = body.get("quantity");
 
        if (barcode == null || action == null || qtyObj == null) {
            throw new IllegalArgumentException("barcode, action, and quantity are required");
        }
        if (!action.equals("in") && !action.equals("out")) {
            throw new IllegalArgumentException("action must be 'in' or 'out'");
        }
 
        Product product = productRepository.findByBarcode(barcode)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found for barcode: " + barcode));
 
        int quantity = Integer.parseInt(qtyObj.toString());
        Stock stock = product.getStock();
        int delta = action.equals("in") ? quantity : -quantity;
        int newQty = Math.max(stock.getQuantity() + delta, 0);
        stock.setQuantity(newQty);
        stockRepository.save(stock);
 
        boolean lowStockTriggered = newQty < lowStockThreshold;
        if (lowStockTriggered) {
            emailService.sendLowStockAlert(product, newQty);
            notificationService.log(product, "low_stock",
                    product.getName() + " is low on stock (" + newQty + " units remaining)");
        }
 
        Map<String, Object> response = new HashMap<>();
        response.put("product_id", product.getProductId());
        response.put("name", product.getName());
        response.put("new_quantity", newQty);
        response.put("lowStockTriggered", lowStockTriggered);
        return response;
    }
 
    public List<Product> getLowStockProducts() {
        return stockRepository.findByQuantityLessThan(lowStockThreshold).stream()
                .map(Stock::getProduct)
                .collect(Collectors.toList());
    }

    private void requireAdmin(Long actingUserId) {
        if (actingUserId == null) {
            throw new ForbiddenException("You must be signed in as an admin to do this.");
        }
        User actingUser = userRepository.findById(actingUserId)
                .orElseThrow(() -> new ForbiddenException("You must be signed in as an admin to do this."));
        if (!"admin".equals(actingUser.getRole())) {
            throw new ForbiddenException("Only admins can update stock.");
        }
    }
}