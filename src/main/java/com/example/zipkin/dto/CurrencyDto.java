package com.example.zipkin.dto;

import com.example.zipkin.domain.Currency;

public record CurrencyDto(Long id, String code, String name, String symbol) {
    public static CurrencyDto get(Currency currency) {
        return new CurrencyDto(
                currency.getId(),
                currency.getCode(),
                currency.getName(),
                currency.getSymbol()
        );
    }

    public Currency toEntity() {
        Currency currency = new Currency();
        currency.setId(this.id);
        currency.setCode(this.code);
        currency.setName(this.name);
        currency.setSymbol(this.symbol);
        return currency;
    }
}
