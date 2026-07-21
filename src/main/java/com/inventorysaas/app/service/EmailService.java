package com.inventorysaas.app.service;

import com.inventorysaas.app.entity.Product;
import com.inventorysaas.app.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${app.admin-email}")
    private String adminEmail;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.frontend-url:http://localhost:5173}")
    private String frontendUrl;

    public void sendLowStockAlert(Product product, int newQuantity) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(adminEmail);
            message.setSubject("Low Stock Alert: " + product.getName());
            message.setText(
                "This is an automated alert from B2B Inventory Hub.\n\n" +
                "Product: " + product.getName() + "\n" +
                "SKU / Barcode: " + product.getBarcode() + "\n" +
                "Current Quantity: " + newQuantity + " units\n" +
                "Threshold: 10 units\n\n" +
                "Please restock this item soon to avoid running out."
            );
            mailSender.send(message);
        } catch (Exception e) {
            // Don't let an email failure break the stock update itself —
            // just log it so the scan flow keeps working even if SMTP is misconfigured.
            System.err.println("Failed to send low-stock email: " + e.getMessage());
        }
    }

    public void sendPasswordResetEmail(User user, String token) {
        String resetLink = frontendUrl + "/?resetToken=" + token;
        // Always visible in the terminal — handy for local testing even if email delivery has issues.
        System.out.println("[Password Reset] Link for " + user.getEmail() + ": " + resetLink);
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(user.getEmail());
            message.setSubject("Reset your B2B Inventory Hub password");
            message.setText(
                "Hi " + user.getName() + ",\n\n" +
                "We received a request to reset your password. Click the link below to choose a new one:\n\n" +
                resetLink + "\n\n" +
                "This link expires in 15 minutes. If you didn't request this, you can safely ignore this email."
            );
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Failed to send password reset email: " + e.getMessage());
        }
    }
}
