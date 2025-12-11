package com.example.zipkin.repository;

import com.example.zipkin.domain.Currency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CurrencyRepository extends JpaRepository<Currency, Long> {
    @Query(value = "SELECT * FROM currency", nativeQuery = true)
    List<Currency> findAllCurrencies();

    Optional<Currency> findByCodeIgnoreCase(String code);
}
