package com.inventorysaas.app.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.inventorysaas.app.entity.Product;
import com.inventorysaas.app.entity.Stock;
import com.inventorysaas.app.entity.User;
import com.inventorysaas.app.exception.ForbiddenException;
import com.inventorysaas.app.exception.ResourceNotFoundException;
import com.inventorysaas.app.repository.ProductRepository;
import com.inventorysaas.app.repository.UserRepository;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    public Product getByBarcode(String barcode) {
        return productRepository.findByBarcode(barcode)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with barcode: " + barcode));
    }

    // body: { "name": "...", "barcode": "...", "category": "...", "unitPrice": 50000, "initial_quantity": 10, "userId": 3 }
    // Only admins can add products.
    public Product createProduct(Map<String, Object> body) {
        requireAdmin(extractUserId(body));

        String name = (String) body.get("name");
        String barcode = (String) body.get("barcode");
        if (name == null || barcode == null) {
            throw new IllegalArgumentException("name and barcode are required");
        }

        Product product = new Product();
        product.setName(name);
        product.setBarcode(barcode);
        product.setCategory((String) body.get("category"));
        product.setUnitPrice(toBigDecimal(firstNonNull(body.get("unitPrice"), body.get("unit_price"))));

        Object emojiObj = body.get("emoji");
        String emoji = emojiObj != null && !emojiObj.toString().trim().isEmpty()
                ? emojiObj.toString().trim()
                : autoEmoji(product.getCategory(), name);
        product.setEmoji(emoji);

        Stock stock = new Stock();
        stock.setProduct(product);
        Object qtyObj = firstNonNull(body.get("initial_quantity"), body.get("initialQuantity"));
        String qtyStr = qtyObj == null ? null : qtyObj.toString().trim();
        stock.setQuantity((qtyStr == null || qtyStr.isEmpty()) ? 0 : Integer.valueOf(qtyStr));
        product.setStock(stock);

        return productRepository.save(product);
    }

    // body: { "name": "...", "category": "...", "unitPrice": 55000, "barcode": "...", "userId": 3 }
    // Only admins can edit products.
    public Product updateProduct(Long id, Map<String, Object> body) {
        requireAdmin(extractUserId(body));

        Product product = getById(id);

        if (body.get("name") != null) product.setName((String) body.get("name"));
        if (body.get("category") != null) product.setCategory((String) body.get("category"));
        if (body.get("barcode") != null) product.setBarcode((String) body.get("barcode"));
        if (body.get("emoji") != null) product.setEmoji((String) body.get("emoji"));
        Object priceObj = firstNonNull(body.get("unitPrice"), body.get("unit_price"));
        if (priceObj != null) product.setUnitPrice(toBigDecimal(priceObj));

        return productRepository.save(product);
    }

    // Picks a reasonable default emoji from the category or product name,
    // so products still look right even if the user doesn't set one.
    // Checked in order — more specific matches first, broader category
    // matches last, so "LED bulb" hits 💡 before falling through to 🔌.
    private String autoEmoji(String category, String name) {
        String text = ((category != null ? category : "") + " " + (name != null ? name : "")).toLowerCase();

        // --- specific items ---
        if (text.contains("bulb") || text.contains("lamp") || text.contains("light")) return "💡";
        if (text.contains("paper") || text.contains("notebook") || text.contains("ream")) return "📃";
        if (text.contains("pen") || text.contains("marker")) return "🖊️";
        if (text.contains("pencil")) return "✏️";
        if (text.contains("scissors")) return "✂️";
        if (text.contains("tape") || text.contains("adhesive")) return "🧻";
        if (text.contains("battery") || text.contains("batteries")) return "🔋";
        if (text.contains("cable") || text.contains("wire") || text.contains("cord")) return "🔌";
        if (text.contains("charger")) return "🔌";
        if (text.contains("laptop") || text.contains("computer") || text.contains("pc")) return "💻";
        if (text.contains("monitor") || text.contains("screen") || text.contains("display")) return "🖥️";
        if (text.contains("keyboard")) return "⌨️";
        if (text.contains("mouse")) return "🖱️";
        if (text.contains("printer")) return "🖨️";
        if (text.contains("phone")) return "📱";
        if (text.contains("camera")) return "📷";
        if (text.contains("headphone") || text.contains("earphone") || text.contains("speaker")) return "🎧";
        if (text.contains("router") || text.contains("modem") || text.contains("network")) return "📡";
        if (text.contains("sensor") || text.contains("scanner")) return "📟";
        if (text.contains("valve") || text.contains("pipe") || text.contains("plumb")) return "🔧";
        if (text.contains("bolt") || text.contains("screw") || text.contains("nut") || text.contains("nail")) return "🔩";
        if (text.contains("hammer") || text.contains("wrench") || text.contains("drill")) return "🛠️";
        if (text.contains("gloves")) return "🧤";
        if (text.contains("helmet")) return "⛑️";
        if (text.contains("box") || text.contains("carton") || text.contains("case")) return "📦";
        if (text.contains("bag") || text.contains("sack")) return "🛍️";
        if (text.contains("bottle") || text.contains("jug")) return "🧴";
        if (text.contains("can") || text.contains("tin")) return "🥫";
        if (text.contains("chair")) return "🪑";
        if (text.contains("desk") || text.contains("table")) return "🗄️";
        if (text.contains("shelf") || text.contains("rack")) return "🗃️";
        if (text.contains("chemical") || text.contains("acid") || text.contains("solvent")) return "🧪";
        if (text.contains("cleaning") || text.contains("detergent") || text.contains("soap")) return "🧼";
        if (text.contains("paint")) return "🎨";
        if (text.contains("fabric") || text.contains("textile") || text.contains("cloth")) return "🧵";
        if (text.contains("shirt") || text.contains("clothing") || text.contains("apparel") || text.contains("uniform")) return "👕";
        if (text.contains("shoe") || text.contains("boot")) return "👢";
        if (text.contains("food") || text.contains("grocery") || text.contains("snack")) return "🍽️";
        if (text.contains("water")) return "💧";
        if (text.contains("fuel") || text.contains("gas") || text.contains("oil")) return "⛽";
        if (text.contains("vehicle") || text.contains("truck") || text.contains("car") || text.contains("auto")) return "🚗";
        if (text.contains("tire") || text.contains("tyre") || text.contains("wheel")) return "🛞";
        if (text.contains("medicine") || text.contains("pharma") || text.contains("medical")) return "💊";
        if (text.contains("first aid") || text.contains("bandage")) return "🩹";
        if (text.contains("fire") || text.contains("extinguisher")) return "🧯";
        if (text.contains("lock") || text.contains("key")) return "🔑";
        if (text.contains("label") || text.contains("sticker")) return "🏷️";
        if (text.contains("clip") || text.contains("staple") || text.contains("binder") || text.contains("folder")) return "📎";
        if (text.contains("book") || text.contains("manual")) return "📘";

        // --- broader category fallbacks ---
        if (text.contains("electronic")) return "🔌";
        if (text.contains("hardware")) return "🔩";
        if (text.contains("packaging")) return "📦";
        if (text.contains("tool")) return "🛠️";
        if (text.contains("furniture")) return "🪑";
        if (text.contains("stationery") || text.contains("office")) return "🖊️";

        return "📦";
    }

    public void deleteProduct(Long id, Long actingUserId) {
        requireAdmin(actingUserId);
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }

    // One-time utility: fills in emoji for any product that doesn't have one yet.
    // Safe to call repeatedly — only touches products where emoji is null/blank.
    public int backfillEmojis() {
        List<Product> products = productRepository.findAll();
        int updated = 0;
        for (Product product : products) {
            if (product.getEmoji() == null || product.getEmoji().trim().isEmpty()) {
                product.setEmoji(autoEmoji(product.getCategory(), product.getName()));
                productRepository.save(product);
                updated++;
            }
        }
        return updated;
    }

    private Object firstNonNull(Object a, Object b) {
        return a != null ? a : b;
    }

    private java.math.BigDecimal toBigDecimal(Object val) {
        if (val == null) return null;
        return new java.math.BigDecimal(val.toString());
    }

    private Long extractUserId(Map<String, Object> body) {
        Object userIdObj = body.get("userId");
        return userIdObj != null ? Long.valueOf(userIdObj.toString()) : null;
    }

    private void requireAdmin(Long actingUserId) {
        if (actingUserId == null) {
            throw new ForbiddenException("You must be signed in as an admin to do this.");
        }
        User actingUser = userRepository.findById(actingUserId)
                .orElseThrow(() -> new ForbiddenException("You must be signed in as an admin to do this."));
        if (!"admin".equals(actingUser.getRole())) {
            throw new ForbiddenException("Only admins can manage products.");
        }
    }
}