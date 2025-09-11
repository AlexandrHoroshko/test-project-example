package com.solidgate.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.solidgate.api.cardpaymentsapi.client.CardPaymentsApiClient;
import com.solidgate.api.common.factory.ApiClientFactory;
import com.solidgate.api.paymentpageapi.client.PaymentPageApiClient;
import com.solidgate.config.ConfigManager;

import lombok.Getter;

/**
 * Main API manager that provides access to all configured API clients
 * Singleton pattern ensures consistent configuration across the application
 */
@Getter
public class ApiManager {

    // region Variables
    private final ConfigManager configManager;
    private final ObjectMapper objectMapper;
    private final ApiClientFactory clientFactory;
    private final PaymentPageApiClient paymentPageClient;
    private final CardPaymentsApiClient cardPaymentsClient;
    // endregion

    // region Constructors
    /**
     * Thread-safe holder pattern for singleton
     */
    private static class Holder {
        private static final ApiManager INSTANCE = new ApiManager();
    }

    private ApiManager() {
        this.configManager = ConfigManager.getInstance();
        this.objectMapper = createObjectMapper();
        this.clientFactory = new ApiClientFactory(configManager, objectMapper);
        this.paymentPageClient = clientFactory.createPaymentPageClient();
        this.cardPaymentsClient = clientFactory.createCardPaymentsClient();
    }
    // endregion

    // region Getters
    public static ApiManager getInstance() {
        return Holder.INSTANCE;
    }
    // endregion

    // region Service methods
    private ObjectMapper createObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);
        return mapper;
    }
    // endregion
}
