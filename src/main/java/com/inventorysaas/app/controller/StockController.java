package com.inventorysaas.app.controller;

import com.inventorysaas.app.entity.Product;
import com.inventorysaas.app.service.StockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stock")
public class StockController {

    @Autowired
    private StockService stockService;

    // PUT update stock (stock-in or stock-out) by barcode scan
    // body: { "barcode": "...", "action": "in" | "out", "quantity": 5 }
    @PutMapping("/scan")
    public Map<String, Object> scanStock(@RequestBody Map<String, Object> body) {
        return stockService.scanStock(body);
    }

    // GET products below the low-stock threshold
    @GetMapping("/low-stock")
    public List<Product> getLowStock() {
        return stockService.getLowStockProducts();
    }
}
