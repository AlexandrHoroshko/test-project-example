package com.solidgate.api.paymentpageapi.dto;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.github.javafaker.Faker;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PaymentPageRequest {

    @JsonProperty("order")
    private Order order;

    @JsonProperty("page_customization")
    private PageCustomization pageCustomization;

    public static PaymentPageRequest fillRequiredFieldsWithDefaultValues() {
        Faker faker = Faker.instance();
        return PaymentPageRequest.builder()
                .order(Order.builder()
                        .orderId(UUID.randomUUID().toString())
                        .amount(100)
                        .currency("USD")
                        .orderDescription(faker.lorem().sentence())
                        .type("auth")
                        .build())
                .pageCustomization(PageCustomization.builder()
                        .publicName(faker.funnyName().name())
                        .build())
                .build();
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Order {

        @JsonProperty("order_id")
        private String orderId;

        @JsonProperty("amount")
        private Integer amount;

        @JsonProperty("currency")
        private String currency;

        @JsonProperty("order_description")
        private String orderDescription;

        @JsonProperty("type")
        private String type;

    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class PageCustomization {

        @JsonProperty("public_name")
        private String publicName;
    }

}
