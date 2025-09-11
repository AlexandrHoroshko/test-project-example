package com.solidgate.core;

import com.codeborne.selenide.Configuration;
import com.solidgate.config.ConfigManager;

/**
 * WebDriver factory using Selenide's built-in WebDriver management
 * Selenide automatically downloads and manages WebDriver binaries
 * Can be extended to support remote browsers (Selenoid, etc.)
 */
public final class WebDriverFactory {

    private static final ConfigManager config = ConfigManager.getInstance();

    public static void setupSelenideConfiguration() {
        Configuration.browser = config.getBrowserName();
        Configuration.headless = config.isHeadless();
        Configuration.browserSize = config.getWindowSize();
        Configuration.timeout = config.getPageLoadTimeout();
        Configuration.baseUrl = config.getFrontendUrl();
        Configuration.screenshots = config.isScreenshotsEnabled();
        Configuration.savePageSource = config.isPageSourceEnabled();
        Configuration.reopenBrowserOnFail = false;
    }

}