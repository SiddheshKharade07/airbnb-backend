package com.hnkharade.projects.airBnbApp.strategy;

import com.hnkharade.projects.airBnbApp.entity.Inventory;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@RequiredArgsConstructor
public class UrgencyPricingStrategy implements PricingStrategy {

    private final PricingStrategy wrapped;

    @Override
    public BigDecimal calculatePrice(Inventory inventory) {
        BigDecimal price = wrapped.calculatePrice(inventory);

        LocalDate today = LocalDate.now();
        if (inventory.getDate().isBefore(today.plusDays(7)) && !inventory.getDate().isBefore(today)) {
            price = price.multiply(BigDecimal.valueOf(1.15));
        }

        return price;
    }
}
