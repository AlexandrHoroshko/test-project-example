package com.solidgate.api.paymentpageapi.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.solidgate.api.common.client.BaseApiClient;
import com.solidgate.api.common.response.ApiResponse;
import com.solidgate.api.paymentpageapi.dto.PaymentPageRequest;
import com.solidgate.api.paymentpageapi.dto.PaymentPageResponse;
import com.solidgate.api.paymentpageapi.service.PaymentPageApiService;
import com.solidgate.config.ConfigManager;

import io.qameta.allure.Step;
import retrofit2.Call;

import java.util.concurrent.CompletableFuture;

public class PaymentPageApiClient extends BaseApiClient {

    // region Variables
    private final PaymentPageApiService paymentPageService;
    // endregion

    // region Constructors
    public PaymentPageApiClient(PaymentPageApiService paymentPageService,
            ConfigManager configManager,
            ObjectMapper objectMapper) {
        super(configManager, objectMapper);
        this.paymentPageService = paymentPageService;
    }
    // endregion

    // region Create Payment Page
    @Step("Create payment page via API")
    public ApiResponse<PaymentPageResponse> createPaymentPage(PaymentPageRequest request) {
        Call<PaymentPageResponse> call = paymentPageService.createPaymentPage(request);
        return executeCall(call);
    }

    @Step("Create payment page via API")
    public CompletableFuture<ApiResponse<PaymentPageResponse>> createPaymentPageAsync(PaymentPageRequest request) {
        Call<PaymentPageResponse> call = paymentPageService.createPaymentPage(request);
        return executeCallAsync(call);
    }
    // endregion
}
