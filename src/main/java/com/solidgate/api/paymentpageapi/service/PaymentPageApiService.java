package com.solidgate.api.paymentpageapi.service;

import com.solidgate.api.paymentpageapi.dto.PaymentPageRequest;
import com.solidgate.api.paymentpageapi.dto.PaymentPageResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface PaymentPageApiService {

    @POST("init")
    Call<PaymentPageResponse> createPaymentPage(@Body PaymentPageRequest request);
}
