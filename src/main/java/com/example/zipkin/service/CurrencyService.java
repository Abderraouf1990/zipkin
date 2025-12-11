package com.example.zipkin.service;

import com.example.zipkin.dto.CurrencyDto;
import com.example.zipkin.exception.BadRequestException;
import com.example.zipkin.exception.CurrencyNotFoundException;
import com.example.zipkin.repository.CurrencyRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class CurrencyService  {
    private final Logger log = LoggerFactory.getLogger(CurrencyService.class);

    final private static String CURRENCIES_NOT_FOUND = "Currencies not found";

    private final Counter currencyCreatedCounter;
    private final Timer currencyCreationTimer;
    private final AtomicInteger activeCurrencyCreationRequests;

    private final CurrencyRepository currencyRepository;
    public CurrencyService(MeterRegistry registry, CurrencyRepository currencyRepository) {
        currencyCreatedCounter = Counter.builder("currencies.created")
                .description("Number of currencies created")
                .register(registry);

        currencyCreationTimer = Timer.builder("currencies.creation.time")
                .description("Time taken to create a currency")
                .register(registry);

        activeCurrencyCreationRequests = new AtomicInteger(0);
        Gauge.builder("currencies.creation.active.requests", () -> activeCurrencyCreationRequests)
                .description("Active currency creation requests")
                .register(registry);
        this.currencyRepository = currencyRepository;
    }

    public CurrencyDto createCurrency(CurrencyDto currencyDto) {
        log.info("Creating currency: {}", currencyDto);
        return currencyCreationTimer.record(() -> {
            activeCurrencyCreationRequests.incrementAndGet();
            try {
                var currency = currencyRepository.save(currencyDto.toEntity());
                currencyCreatedCounter.increment();
                return CurrencyDto.get(currency);
            } catch (Exception ex){
                throw new BadRequestException(ex.getMessage());
            } finally {
                activeCurrencyCreationRequests.decrementAndGet();
            }
        });
    }

    @Transactional(readOnly = true)
    public List<CurrencyDto> findCurrencies() throws CurrencyNotFoundException {
        log.info("Finding all currencies");
        final var currencyList = currencyRepository.findAllCurrencies();
        return Optional.ofNullable(currencyList).filter(list -> !list.isEmpty())
                .orElseThrow(() ->
                        new CurrencyNotFoundException(CURRENCIES_NOT_FOUND))
                .stream().map(CurrencyDto::get)
                .toList();

    }

    public CurrencyDto findCurrencyByCode(String code) {
        log.info("Finding currency with code: {}", code);
        var currency = currencyRepository.findByCodeIgnoreCase(code)
                .orElseThrow(() -> new CurrencyNotFoundException("Currency with code " + code + " not found"));
        return CurrencyDto.get(currency);
    }

    public CurrencyDto updateCurrency(CurrencyDto currencyDto) {
        log.info("Updating currency with id: {}", currencyDto.id());
        var existingCurrency = currencyRepository.findById(currencyDto.id())
                .orElseThrow(() -> new CurrencyNotFoundException("Currency with id " + currencyDto.id() + " not found"));

        existingCurrency.setCode(currencyDto.code());
        existingCurrency.setName(currencyDto.name());
        existingCurrency.setSymbol(currencyDto.symbol());

        var updatedCurrency = currencyRepository.save(existingCurrency);
        return CurrencyDto.get(updatedCurrency);
    }
}