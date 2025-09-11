package com.solidgate.e2e.tests.paymentpage;

import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import com.solidgate.api.cardpaymentsapi.dto.OrderStatusResponse.Transaction;
import com.solidgate.api.paymentpageapi.dto.PaymentPageRequest;
import com.solidgate.e2e.tests.BaseTest;
import com.solidgate.enums.TestPaymentCardsEnum;
import com.solidgate.ui.pages.PaymentPage;
import com.solidgate.ui.pages.SuccessfulPaymentPage;
import com.solidgate.utils.RunTwiceOnFailureInterceptor;
import com.solidgate.utils.testdata.TestPaymentCard;
import com.codeborne.selenide.Condition;

import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;

@Epic("Payment Processing")
@Feature("Successful Payment Flow")
public class SuccessPaymentTest extends BaseTest {

    private PaymentPage paymentPage;
    private SuccessfulPaymentPage successfulPaymentPage;
    private PaymentPageRequest paymentPageRequest;

    private boolean isFirstTimeRun = true;

    @BeforeClass
    public void successfulPayment() {
        paymentPageRequest = PaymentPageRequest.fillRequiredFieldsWithDefaultValues();
        String createdPaymentPageUrl = API_MANAGER
                .getPaymentPageClient()
                .createPaymentPage(paymentPageRequest)
                .getDataOrThrow()
                .getUrl();

        paymentPage = PaymentPage.openPaymentPage(createdPaymentPageUrl);

        TestPaymentCard testCard = new TestPaymentCard(TestPaymentCardsEnum.SUCCESS);
        successfulPaymentPage = paymentPage.successfulPaymentByCard(testCard, CONFIG.getTestUserEmail());
    }

    @Test(priority = 0, groups = { "smoke", "regression", "paymentPage" })
    @Description("Verify that successful payment page displays correct status message")
    @Story("Payment Page Validation")
    @Severity(SeverityLevel.CRITICAL)
    public void successfulPaymentPageOpenedTest() {
        Allure.step("Verify payment status on successful payment page", () -> {
            successfulPaymentPage
                    .getPaymentStatus()
                    .shouldHave(Condition.exactText(LOCALE_MANAGER.getText("payment.status.success")));
        });
    }

    @Test(priority = 1, groups = { "smoke", "regression",
            "paymentPage" }, retryAnalyzer = RunTwiceOnFailureInterceptor.class)
    @Description("Verify that order status API returns correct transaction details after successful payment")
    @Story("Order Status Validation")
    @Severity(SeverityLevel.CRITICAL)
    public void successfulOrderStatusReturnedTest() {
        Transaction transaction = API_MANAGER
                .getCardPaymentsClient()
                .getOrderStatus(paymentPageRequest.getOrder().getOrderId())
                .getDataOrThrow()
                .getAllTransactions()
                .get(0);

        // Added just to show how retries work
        if (isFirstTimeRun) {
            isFirstTimeRun = false;
            throw new RuntimeException("Test failed");
        }

        Allure.step("Verify order status, amount and currency", () -> {
            SoftAssert softAssert = new SoftAssert();
            softAssert.assertEquals(transaction.getStatus(), "success");
            softAssert.assertEquals(transaction.getAmount(),
                    paymentPageRequest.getOrder().getAmount());
            softAssert.assertEquals(transaction.getCurrency(),
                    paymentPageRequest.getOrder().getCurrency());
            softAssert.assertAll();
        });
    }

}
