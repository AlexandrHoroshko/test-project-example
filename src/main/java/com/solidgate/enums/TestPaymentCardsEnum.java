package com.solidgate.enums;

import lombok.Getter;

@Getter
public enum TestPaymentCardsEnum {

    SUCCESS("4067429974719265"),
    VISA("4532456618142692"),
    MASTERCARD("5329777445319300"),
    AMEX("371495481347626");

    private final String cardNumber;

    TestPaymentCardsEnum(String cardNumber) {
        this.cardNumber = cardNumber;
    }

}
