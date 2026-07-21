package com.inventorysaas.app.repository;

import com.inventorysaas.app.entity.StockRequest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockRequestRepository extends JpaRepository<StockRequest, Long> {
}
