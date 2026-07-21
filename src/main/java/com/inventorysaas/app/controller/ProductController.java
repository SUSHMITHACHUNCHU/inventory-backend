package com.inventorysaas.app.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.inventorysaas.app.entity.Product;
import com.inventorysaas.app.service.ProductService;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    // GET all products with current stock quantity
    @GetMapping
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    // GET single product by ID
    @GetMapping("/{id}")
    public Product getById(@PathVariable Long id) {
        return productService.getById(id);
    }

    // GET single product by barcode (used for barcode scan lookup)
    @GetMapping("/barcode/{barcode}")
    public Product getByBarcode(@PathVariable String barcode) {
        return productService.getByBarcode(barcode);
    }

    // POST create new product + initial stock
    // body: { "name": "...", "barcode": "...", "category": "...", "unitPrice": 50000, "initial_quantity": 10 }
    @PostMapping
    public ResponseEntity<Product> createProduct(@RequestBody Map<String, Object> body) {
        return ResponseEntity.status(201).body(productService.createProduct(body));
    }

    // PUT update an existing product's details (name, category, unitPrice, barcode — not stock quantity)
    @PutMapping("/{id}")
    public Product updateProduct(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return productService.updateProduct(id, body);
    }

    // DELETE a product (and its stock row, via cascade). Only admins can delete.
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteProduct(@PathVariable Long id, @RequestParam(required = false) Long userId) {
        productService.deleteProduct(id, userId);
        return ResponseEntity.ok(Map.of("message", "Product deleted", "product_id", id));
    }

    // One-time utility: fills in emoji for any product missing one. Safe to call more than once.
    @PostMapping("/backfill-emojis")
    public Map<String, Object> backfillEmojis() {
        int updated = productService.backfillEmojis();
        return Map.of("updated", updated);
    }
}