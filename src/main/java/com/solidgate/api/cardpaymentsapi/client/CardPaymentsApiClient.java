package com.solidgate.api.cardpaymentsapi.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.solidgate.api.cardpaymentsapi.dto.OrderStatusRequest;
import com.solidgate.api.cardpaymentsapi.dto.OrderStatusResponse;
import com.solidgate.api.cardpaymentsapi.service.CardPaymentsApiService;
import com.solidgate.api.common.client.BaseApiClient;
import com.solidgate.api.common.response.ApiResponse;
import com.solidgate.config.ConfigManager;
import io.qameta.allure.Step;
import retrofit2.Call;

import java.util.concurrent.CompletableFuture;

public class CardPaymentsApiClient extends BaseApiClient {

    // region Variables
    private final CardPaymentsApiService paymentStatusService;
    // endregion

    // region Constructors
    public CardPaymentsApiClient(CardPaymentsApiService paymentStatusService,
            ConfigManager configManager,
            ObjectMapper objectMapper) {
        super(configManager, objectMapper);
        this.paymentStatusService = paymentStatusService;
    }
    // endregion

    // region Get Order Status
    @Step("Get order status via API")
    public ApiResponse<OrderStatusResponse> getOrderStatus(String orderId) {
        OrderStatusRequest request = new OrderStatusRequest(orderId);
        Call<OrderStatusResponse> call = paymentStatusService.getOrderStatus(request);
        return executeCall(call);
    }

    @Step("Get order status via API")
    public CompletableFuture<ApiResponse<OrderStatusResponse>> getOrderStatusAsync(String orderId) {
        OrderStatusRequest request = new OrderStatusRequest(orderId);
        Call<OrderStatusResponse> call = paymentStatusService.getOrderStatus(request);
        return executeCallAsync(call);
    }
    // endregion
}
