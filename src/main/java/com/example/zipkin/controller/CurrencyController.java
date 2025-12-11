package com.example.zipkin.controller;

import com.example.zipkin.service.CurrencyService;
import com.example.zipkin.dto.CurrencyDto;
import com.example.zipkin.exception.CurrencyNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/currency")
public class CurrencyController {

    private final Logger log = LoggerFactory.getLogger(CurrencyController.class);

    private final CurrencyService currencyService;

    public CurrencyController(CurrencyService currencyService) {
        this.currencyService = currencyService;
    }

    @PostMapping
    public ResponseEntity<CurrencyDto> createCurrency(@RequestBody CurrencyDto currencyDto) throws CurrencyNotFoundException {
        log.info("Request to create currency: {}", currencyDto);
        CurrencyDto currencyDto1 = currencyService.createCurrency(currencyDto);
        return ResponseEntity.ok().body(currencyDto1);
    }

    @PutMapping
    public ResponseEntity<CurrencyDto> updateCurrency(@RequestBody CurrencyDto currencyDto) throws CurrencyNotFoundException {
        log.info("Request to update currency: {}", currencyDto);
        CurrencyDto currencyDto1 = currencyService.updateCurrency(currencyDto);
        return ResponseEntity.ok().body(currencyDto1);
    }

    @GetMapping
    public ResponseEntity<List<CurrencyDto>> getCurrencies() throws CurrencyNotFoundException {
        log.info("Request to get all currencies");
        final var response = currencyService.findCurrencies();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{code}")
    public ResponseEntity<CurrencyDto> getCurrency(@PathVariable String code) throws CurrencyNotFoundException {
        log.info("Request to get all currencies");
        final var response = currencyService.findCurrencyByCode(code);
        return ResponseEntity.ok(response);
    }
}