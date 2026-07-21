package com.inventorysaas.app.service;

import com.inventorysaas.app.entity.Notification;
import com.inventorysaas.app.entity.Product;
import com.inventorysaas.app.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    public List<Notification> getAllNotifications() {
        return notificationRepository.findAllByOrderBySentAtDesc();
    }

    public Notification log(Product product, String type, String message) {
        Notification n = new Notification();
        n.setProduct(product);
        n.setType(type);
        n.setMessage(message);
        return notificationRepository.save(n);
    }
}
