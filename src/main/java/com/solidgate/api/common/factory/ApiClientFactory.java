package com.solidgate.api.common.factory;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.solidgate.api.cardpaymentsapi.client.CardPaymentsApiClient;
import com.solidgate.api.cardpaymentsapi.service.CardPaymentsApiService;
import com.solidgate.api.common.interceptor.AuthenticationInterceptor;
import com.solidgate.api.common.interceptor.ThreadSafeReadableLoggingInterceptor;
import com.solidgate.api.paymentpageapi.client.PaymentPageApiClient;
import com.solidgate.api.paymentpageapi.service.PaymentPageApiService;
import com.solidgate.config.ConfigManager;
import lombok.Getter;
import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.jackson.JacksonConverterFactory;

import java.util.concurrent.TimeUnit;

/**
 * Factory for creating configured API clients with proper interceptors and
 * settings
 */
@Getter
public class ApiClientFactory {

    // region Variables
    private final ConfigManager configManager;
    private final ObjectMapper objectMapper;
    private final OkHttpClient baseHttpClient;
    // endregion

    // region Constructors
    public ApiClientFactory(ConfigManager configManager, ObjectMapper objectMapper) {
        this.configManager = configManager;
        this.objectMapper = objectMapper;
        this.baseHttpClient = createBaseHttpClient();
    }
    // endregion

    // region Clients
    public PaymentPageApiClient createPaymentPageClient() {
        Retrofit retrofit = createRetrofit(configManager.getPaymentPageApiUrl());
        PaymentPageApiService service = retrofit.create(PaymentPageApiService.class);
        return new PaymentPageApiClient(service, configManager, objectMapper);
    }

    public CardPaymentsApiClient createCardPaymentsClient() {
        Retrofit retrofit = createRetrofit(configManager.getCardPaymentsApiUrl());
        CardPaymentsApiService service = retrofit.create(CardPaymentsApiService.class);
        return new CardPaymentsApiClient(service, configManager, objectMapper);
    }
    // endregion

    // region Service methods
    public Retrofit createRetrofit(String baseUrl) {
        return new Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(baseHttpClient)
                .addConverterFactory(JacksonConverterFactory.create(objectMapper))
                .build();
    }

    public <T> T createService(Class<T> serviceClass, String baseUrl) {
        Retrofit retrofit = createRetrofit(baseUrl);
        return retrofit.create(serviceClass);
    }

    private OkHttpClient createBaseHttpClient() {
        ThreadSafeReadableLoggingInterceptor loggingInterceptor = new ThreadSafeReadableLoggingInterceptor();
        AuthenticationInterceptor authInterceptor = new AuthenticationInterceptor(configManager, objectMapper);

        return new OkHttpClient.Builder()
                .addInterceptor(authInterceptor)
                .addInterceptor(loggingInterceptor)
                .connectTimeout(configManager.getApiTimeout(), TimeUnit.MILLISECONDS)
                .readTimeout(configManager.getApiTimeout(), TimeUnit.MILLISECONDS)
                .writeTimeout(configManager.getApiTimeout(), TimeUnit.MILLISECONDS)
                .build();
    }
    // endregion
}
