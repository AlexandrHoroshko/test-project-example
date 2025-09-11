package com.solidgate.utils;

import com.solidgate.config.ConfigManager;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

public class LocaleManager {

    // region Constants
    private static final String LOCALE_FOLDER = "locales/";
    private static final String PROPERTIES_EXTENSION = ".properties";
    private static final String DEFAULT_LOCALE = "en";
    // endregion

    // region Variables
    private final ConcurrentHashMap<String, Properties> localePropertiesCache = new ConcurrentHashMap<>();
    private final ConfigManager configManager;
    // endregion

    // region Constructors
    private static final class Holder {
        private static final LocaleManager INSTANCE = new LocaleManager();
    }

    private LocaleManager() {
        this.configManager = ConfigManager.getInstance();
    }

    public static LocaleManager getInstance() {
        return Holder.INSTANCE;
    }
    // endregion

    // region Properties Loading
    private Properties loadLocaleProperties(String locale) {
        if (localePropertiesCache.containsKey(locale)) {
            return localePropertiesCache.get(locale);
        }

        Properties properties = new Properties();
        String fileName = LOCALE_FOLDER + locale + PROPERTIES_EXTENSION;

        try (InputStream input = getClass().getClassLoader().getResourceAsStream(fileName)) {
            if (input != null) {
                properties.load(input);
                localePropertiesCache.put(locale, properties);
            } else {
                // If specified locale file not found, try to load default locale
                if (!locale.equals(DEFAULT_LOCALE)) {
                    return loadLocaleProperties(DEFAULT_LOCALE);
                } else {
                    throw new IllegalStateException("Unable to find default locale file: " + fileName);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Error loading locale file: " + fileName, e);
        }

        return properties;
    }

    private String getCurrentLocale() {
        return configManager.getProperty("locale", DEFAULT_LOCALE);
    }
    // endregion

    // region Text Retrieval
    public String getText(String key) {
        return getText(key, getCurrentLocale());
    }

    public String getText(String key, String locale) {
        Properties properties = loadLocaleProperties(locale);
        String text = properties.getProperty(key);

        if (text == null && !locale.equals(DEFAULT_LOCALE)) {
            // Fall back to default locale if text not found
            Properties defaultProperties = loadLocaleProperties(DEFAULT_LOCALE);
            text = defaultProperties.getProperty(key);
        }

        return text != null ? text : key;
    }

    public String getTextWithDefault(String key, String defaultValue) {
        Properties properties = loadLocaleProperties(getCurrentLocale());
        String text = properties.getProperty(key);

        if (text == null && !getCurrentLocale().equals(DEFAULT_LOCALE)) {
            // Fall back to default locale if text not found
            Properties defaultProperties = loadLocaleProperties(DEFAULT_LOCALE);
            text = defaultProperties.getProperty(key);
        }

        return text != null ? text : defaultValue;
    }

    public void clearCache() {
        localePropertiesCache.clear();
    }

    public java.util.Set<String> getSupportedLocales() {
        return localePropertiesCache.keySet();
    }
    // endregion
}
