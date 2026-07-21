package com.inventorysaas.app.controller;

import com.inventorysaas.app.entity.StockRequest;
import com.inventorysaas.app.service.StockRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stock-requests")
public class StockRequestController {

    @Autowired
    private StockRequestService stockRequestService;

    // GET all stock requests
    @GetMapping
    public List<StockRequest> getAllRequests() {
        return stockRequestService.getAllRequests();
    }

    // POST request an out-of-stock item
    // body: { "customerName": "...", "customerEmail": "...", "barcode": "..." }
    @PostMapping
    public ResponseEntity<StockRequest> createRequest(@RequestBody Map<String, Object> body) {
        return ResponseEntity.status(201).body(stockRequestService.createRequest(body));
    }

    // PUT update request status (pending -> notified -> fulfilled)
    // Only admins can do this. body: { "status": "notified", "userId": 3 }
    @PutMapping("/{id}/status")
    public StockRequest updateStatus(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        String status = (String) body.get("status");
        Long userId = body.get("userId") != null ? Long.valueOf(body.get("userId").toString()) : null;
        return stockRequestService.updateStatus(id, status, userId);
    }
}
