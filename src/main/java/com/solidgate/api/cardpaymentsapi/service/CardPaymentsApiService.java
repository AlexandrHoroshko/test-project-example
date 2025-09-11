package com.solidgate.api.cardpaymentsapi.service;

import com.solidgate.api.cardpaymentsapi.dto.OrderStatusRequest;
import com.solidgate.api.cardpaymentsapi.dto.OrderStatusResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface CardPaymentsApiService {

    @POST("status")
    Call<OrderStatusResponse> getOrderStatus(@Body OrderStatusRequest request);
}
