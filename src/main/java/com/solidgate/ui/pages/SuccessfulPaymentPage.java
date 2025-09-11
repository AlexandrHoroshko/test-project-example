package com.solidgate.ui.pages;

import static com.codeborne.selenide.Selenide.$;

import org.openqa.selenium.By;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

public class SuccessfulPaymentPage extends BasePage {

    // region Locators
    private static final By TEXT_PAYMENT_STATUS_LOCATOR = By.cssSelector("[data-testid='status-title']");
    // endregion

    // region Constructors
    private SuccessfulPaymentPage() {
    }

    public static SuccessfulPaymentPage initSuccessfulPaymentPage() {
        return new SuccessfulPaymentPage();
    }
    // endregion

    // region Payment Status
    @Step("Get payment status")
    public SelenideElement getPaymentStatus() {
        return $(TEXT_PAYMENT_STATUS_LOCATOR);
    }

    @Step("Wait for payment status to appear")
    public void waitForPaymentStatusToAppear() {
        getPaymentStatus().should(Condition.appear);
    }
    // endregion

}
