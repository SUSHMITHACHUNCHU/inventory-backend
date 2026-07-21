package com.inventorysaas.app.repository;

import com.inventorysaas.app.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StockRepository extends JpaRepository<Stock, Long> {
    List<Stock> findByQuantityLessThan(int threshold);
}
