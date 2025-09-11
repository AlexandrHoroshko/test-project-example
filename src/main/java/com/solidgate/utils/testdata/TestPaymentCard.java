package com.solidgate.utils.testdata;

import lombok.Getter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import com.solidgate.enums.TestPaymentCardsEnum;

@Getter
public class TestPaymentCard {

    private final String cardNumber;
    private final String expiry;
    private final String cvv;

    public TestPaymentCard(TestPaymentCardsEnum cardType) {
        this.cardNumber = cardType.getCardNumber();
        this.expiry = generateExpiry();
        this.cvv = "123";
    }

    /**
     * Generates a test card expiry date (5 years from current date)
     *
     * @return Formatted expiry date as MM/yy
     */
    private String generateExpiry() {
        return LocalDate
                .now()
                .plusYears(5)
                .format(DateTimeFormatter.ofPattern("MM/yy"));
    }
}
