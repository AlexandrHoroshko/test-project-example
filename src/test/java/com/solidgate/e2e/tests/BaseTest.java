package com.solidgate.e2e.tests;

import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeSuite;
import com.codeborne.selenide.Selenide;
import com.solidgate.api.ApiManager;
import com.solidgate.config.ConfigManager;
import com.solidgate.core.WebDriverFactory;
import com.solidgate.utils.LocaleManager;

/**
 * Base test class containing common setup and teardown methods
 */
public abstract class BaseTest {

    protected static final ConfigManager CONFIG = ConfigManager.getInstance();
    protected static final ApiManager API_MANAGER = ApiManager.getInstance();
    protected static final LocaleManager LOCALE_MANAGER = LocaleManager.getInstance();

    @BeforeSuite
    public void setUpSuite() {
        WebDriverFactory.setupSelenideConfiguration();
    }

    @BeforeClass
    public void openBrowser() {
        Selenide.open();
    }

    @AfterClass
    public void closeBrowser() {
        Selenide.closeWebDriver();
    }

}
