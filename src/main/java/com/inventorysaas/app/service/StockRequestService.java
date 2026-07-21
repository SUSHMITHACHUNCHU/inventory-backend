package com.inventorysaas.app.service;

import com.inventorysaas.app.entity.Product;
import com.inventorysaas.app.entity.StockRequest;
import com.inventorysaas.app.entity.User;
import com.inventorysaas.app.exception.ForbiddenException;
import com.inventorysaas.app.exception.ResourceNotFoundException;
import com.inventorysaas.app.repository.ProductRepository;
import com.inventorysaas.app.repository.StockRequestRepository;
import com.inventorysaas.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class StockRequestService {

    @Autowired
    private StockRequestRepository stockRequestRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    public List<StockRequest> getAllRequests() {
        return stockRequestRepository.findAll();
    }

    // body: { "customerName": "...", "customerEmail": "...", "barcode": "..." }
    public StockRequest createRequest(Map<String, Object> body) {
        String customerName = (String) body.get("customerName");
        String customerEmail = (String) body.get("customerEmail");
        String barcode = (String) body.get("barcode");

        if (customerEmail == null || barcode == null) {
            throw new IllegalArgumentException("customerEmail and barcode are required");
        }

        User user = userRepository.findByEmail(customerEmail).orElseGet(() -> {
            User newUser = new User();
            newUser.setName(customerName != null ? customerName : customerEmail);
            newUser.setEmail(customerEmail);
            newUser.setRole("consumer");
            newUser.setPasswordHash("UNSET");
            return userRepository.save(newUser);
        });

        Product product = productRepository.findByBarcode(barcode)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found for barcode: " + barcode));

        StockRequest request = new StockRequest();
        request.setUser(user);
        request.setProduct(product);
        request.setStatus("pending");

        return stockRequestRepository.save(request);
    }

    public StockRequest updateStatus(Long requestId, String status, Long actingUserId) {
        requireAdmin(actingUserId);

        StockRequest request = stockRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Stock request not found with id: " + requestId));
        request.setStatus(status);
        return stockRequestRepository.save(request);
    }

    private void requireAdmin(Long actingUserId) {
        if (actingUserId == null) {
            throw new ForbiddenException("You must be signed in as an admin to do this.");
        }
        User actingUser = userRepository.findById(actingUserId)
                .orElseThrow(() -> new ForbiddenException("You must be signed in as an admin to do this."));
        if (!"admin".equals(actingUser.getRole())) {
            throw new ForbiddenException("Only admins can update stock request status.");
        }
    }
}
