package com.solidgate.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Configuration manager to handle application properties
 */
public class ConfigManager {

    // region Constants
    private static final String CONFIG_FILE = "config.properties";
    // endregion

    // region Variables
    private Properties properties;
    // endregion

    // region Constructors
    private static final class Holder {
        private static final ConfigManager INSTANCE = new ConfigManager();
    }

    private ConfigManager() {
        loadProperties();
    }

    public static ConfigManager getInstance() {
        return Holder.INSTANCE;
    }
    // endregion

    // region Properties
    private void loadProperties() {
        properties = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input != null) {
                properties.load(input);
            } else {
                throw new IllegalStateException("Unable to find " + CONFIG_FILE);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Error loading " + CONFIG_FILE, e);
        }
    }

    public String getProperty(String key) {
        return System.getProperty(key, properties.getProperty(key));
    }

    public String getProperty(String key, String defaultValue) {
        return System.getProperty(key, properties.getProperty(key, defaultValue));
    }

    public int getIntProperty(String key) {
        return Integer.parseInt(getProperty(key));
    }

    public int getIntProperty(String key, int defaultValue) {
        String value = getProperty(key);
        return value != null ? Integer.parseInt(value) : defaultValue;
    }

    public boolean getBooleanProperty(String key) {
        return Boolean.parseBoolean(getProperty(key));
    }

    public boolean getBooleanProperty(String key, boolean defaultValue) {
        String value = getProperty(key);
        return value != null ? Boolean.parseBoolean(value) : defaultValue;
    }
    // endregion

    // region Browser Configuration
    public String getBrowserName() {
        return getProperty("browser.name", "chrome");
    }

    public boolean isHeadless() {
        return getBooleanProperty("browser.headless", false);
    }

    public String getWindowSize() {
        return getProperty("browser.window.size", "1920x1080");
    }

    public long getPageLoadTimeout() {
        return getIntProperty("browser.page.load.timeout", 30000);
    }

    public long getImplicitWait() {
        return getIntProperty("browser.implicit.wait", 10000);
    }
    // endregion

    // region Application URLs
    public String getFrontendUrl() {
        return getProperty("frontend.url");
    }

    public String getPaymentPageApiUrl() {
        return getProperty("api.url.payment.page");
    }

    public String getCardPaymentsApiUrl() {
        return getProperty("api.url.card.payments");
    }
    // endregion

    // region API Configuration
    public int getApiTimeout() {
        return getIntProperty("api.timeout", 30000);
    }
    // endregion

    // region Configuration
    public String getMerchantId() {
        return getProperty("public.key");
    }

    public String getPublicKey() {
        return getProperty("public.key");
    }

    public String getPrivateKey() {
        return getProperty("private.key");
    }
    // endregion

    // region Test Data
    public String getTestUserEmail() {
        return getProperty("test.user.email");
    }

    // endregion

    // region Localization
    public String getLocale() {
        return getProperty("locale", "en");
    }
    // endregion

    // region Reporting
    public boolean isScreenshotsEnabled() {
        return getBooleanProperty("screenshots.enabled", true);
    }

    public boolean isPageSourceEnabled() {
        return getBooleanProperty("page.source.enabled", false);
    }
    // endregion
}
