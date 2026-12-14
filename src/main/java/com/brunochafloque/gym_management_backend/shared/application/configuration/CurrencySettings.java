package com.brunochafloque.gym_management_backend.shared.application.configuration;

import java.util.Currency;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.currency")
public record CurrencySettings(String defaultCurrency) {

  public CurrencySettings {
    try {
      defaultCurrency = Currency.getInstance(defaultCurrency).getCurrencyCode();
    } catch (NullPointerException | IllegalArgumentException exception) {
      throw new IllegalArgumentException(
          "app.currency.default-currency must be a supported ISO 4217 currency code", exception);
    }
  }
}
