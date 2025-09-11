package com.solidgate.ui.pages;

import static com.codeborne.selenide.Selenide.$;

import org.openqa.selenium.By;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import com.solidgate.utils.testdata.TestPaymentCard;

import io.qameta.allure.Step;

public class PaymentPage extends BasePage {

    // region Locators

    // region Form "Pay with card"
    private static final By TEXT_PAYMENT_METHOD_HEADER_LOCATOR = By
            .cssSelector("div[data-testid='payment-method-header']");
    private static final By INPUT_CARD_NUMBER_LOCATOR = By.cssSelector("input[data-testid='cardNumber']");
    private static final By INPUT_CARD_EXPIRY_LOCATOR = By.cssSelector("input[data-testid='cardExpiryDate']");
    private static final By INPUT_CARD_CVV_LOCATOR = By.cssSelector("input[data-testid='cardCvv']");
    private static final By INPUT_EMAIL_LOCATOR = By.cssSelector("input[data-testid='charity-email']");
    private static final By SUBMIT_BUTTON_LOCATOR = By.cssSelector("button[data-testid='submit']");
    // endregion
    // endregion

    // region Constructors

    private PaymentPage() {
    }

    @Step("Open payment page by url")
    public static PaymentPage openPaymentPage(String url) {
        if (url == null) {
            throw new IllegalArgumentException("Payment page URL is null");
        }

        Selenide.open(url);
        return new PaymentPage();
    }

    public static PaymentPage initPaymentPage() {
        return new PaymentPage();
    }
    // endregion

    // region Full actions
    @Step("Make successful payment by card")
    public SuccessfulPaymentPage successfulPaymentByCard(TestPaymentCard testPaymentCard, String email) {

        fillCardNumber(testPaymentCard.getCardNumber());
        fillCardExpiry(testPaymentCard.getExpiry());
        fillCardCvv(testPaymentCard.getCvv());
        fillEmail(email);
        clickSubmitButton();

        SuccessfulPaymentPage successfulPaymentPage = SuccessfulPaymentPage.initSuccessfulPaymentPage();
        successfulPaymentPage.waitForPaymentStatusToAppear();
        return successfulPaymentPage;
    }
    // endregion

    // region Pay with card form

    // region Payment Method header
    @Step("Get payment method header")
    public SelenideElement getPaymentMethodHeader() {
        return $(TEXT_PAYMENT_METHOD_HEADER_LOCATOR);
    }
    // endregion

    // region Card Number input
    @Step("Get card number input")
    public SelenideElement getCardNumberInput() {
        return $(INPUT_CARD_NUMBER_LOCATOR);
    }

    @Step("Fill card number")
    public void fillCardNumber(String cardNumber) {
        getCardNumberInput().setValue(cardNumber);
    }
    // endregion

    // region Card Expiry input
    @Step("Get card expiry input")
    public SelenideElement getCardExpiryInput() {
        return $(INPUT_CARD_EXPIRY_LOCATOR);
    }

    @Step("Fill card expiry")
    public void fillCardExpiry(String cardExpiry) {
        getCardExpiryInput().setValue(cardExpiry);
    }
    // endregion

    // region Card CVV input
    @Step("Get card CVV input")
    public SelenideElement getCardCvvInput() {
        return $(INPUT_CARD_CVV_LOCATOR);
    }
    // endregion

    @Step("Fill card CVV")
    public void fillCardCvv(String cardCvv) {
        getCardCvvInput().setValue(cardCvv);
    }
    // endregion

    // region Email input
    @Step("Get email input")
    public SelenideElement getEmailInput() {
        return $(INPUT_EMAIL_LOCATOR);
    }

    @Step("Fill email")
    public void fillEmail(String email) {
        getEmailInput().setValue(email);
    }
    // endregion

    // region Submit button
    @Step("Get submit button")
    public SelenideElement getSubmitButton() {
        return $(SUBMIT_BUTTON_LOCATOR);
    }

    @Step("Click on submit button")
    public void clickSubmitButton() {
        getSubmitButton().click();
    }
    // endregion

}
