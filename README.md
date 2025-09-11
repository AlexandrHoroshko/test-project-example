# E2E Test Framework

A comprehensive end-to-end test automation framework using Java, Maven, TestNG, Selenide, Retrofit, and Allure reporting.

## Prerequisites

- Java 11 or higher
- Maven 3.6 or higher
- Chrome browser (default browser for tests)
- Allure CLI (optional, for local report generation)

## Configuration

**Configuration file pushed to GIT only for test project, in real world it should never appear in GIT.**

Update test parameters in `src/main/resources/config.properties`:

```properties
# Update with your actual API keys
public.key=your_public_key
private.key=your_private_key

# Browser settings
browser.name=chrome
browser.headless=false
```

## Running Tests

### Run all tests
```bash
mvn clean test
```

### Run tests with custom browser
```bash
mvn clean test -Dbrowser=chrome
```

### Run tests in headless mode
```bash
mvn clean test -Dbrowser.headless=true
```

### Run specific test suite
```bash
mvn clean test -DsuiteXmlFile=testng.xml
```

### Run tests by group/tags
```bash
mvn clean test -Dgroups=smoke
```

## Viewing Test Reports

### Allure Reports (Recommended)

1. **Generate and serve report locally:**
   ```bash
   mvn allure:serve
   ```
   This will automatically open the report in your browser.

2. **Generate static report:**
   ```bash
   mvn allure:report
   ```
   Report will be generated in `allure-report/` directory.

### HTML Reports

Basic HTML reports are available in:
- `build/reports/tests/` - HTML test reports with screenshots
- `target/surefire-reports/` - TestNG default reports

## Project Structure

```
src/
├── main/java/com/solidgate/
│   ├── api/                    # API client classes and services
│   │   ├── cardpaymentsapi/    # Card payments API implementation
│   │   │   ├── client/         # API client classes
│   │   │   ├── dto/            # Data transfer objects
│   │   │   └── service/        # Service layer classes
│   │   ├── paymentpageapi/     # Payment page API implementation
│   │   │   ├── client/         # API client classes
│   │   │   ├── dto/            # Data transfer objects
│   │   │   └── service/        # Service layer classes
│   │   └── common/             # Shared API components
│   │       ├── client/         # Base API client
│   │       ├── factory/        # Factory classes
│   │       ├── interceptor/    # Request/response interceptors
│   │       └── response/       # Common response classes
│   ├── ui/                     # UI automation components
│   │   ├── pages/              # Page Object Model classes
│   │   └── components/         # Reusable UI components
│   ├── core/                   # Core functionality (WebDriver, etc.)
│   ├── utils/                  # Utility classes and test data
│   │   └── testdata/           # Test data classes
│   ├── config/                 # Configuration management
│   └── enums/                  # Enumeration classes
└── test/java/com/solidgate/
    ├── e2e/tests/              # End-to-end test classes
    │   └── paymentpage/        # Payment page specific tests
    ├── dataproviders/          # Test data providers
    └── utils/                  # Test utility classes
```

## Localization Support

### Setting up additional locales

1. **Create locale-specific properties file:**
2. **Add translations for your locale:**
3. **Configure locale in config.properties:**

### Test tagging and groups

Mark tests with TestNG groups for better organization:

```java
@Test(groups = {"smoke", "regression", "locale-specific"})
public void testLocalizedPaymentFlow() {
    // Test with configured locale
    String message = LOCALE_MANAGER.getText("payment.status.success");
    // Or specify locale explicitly:
    String frMessage = LOCALE_MANAGER.getText("payment.status.success", "fr");
    // assertions...
}
```

### Running locale-specific tests

- **All tests with specific locale:** `mvn clean test -Dlocale=fr`
- **Tests by group/tag:** `mvn clean test -Dgroups=smoke`
- **Combined approach:** `mvn clean test -Dlocale=fr -Dgroups=regression`

## Features

- **UI Testing:** Selenide-based web automation
- **API Testing:** Retrofit-based API client
- **Parallel Execution:** Configurable parallel test execution
- **Rich Reporting:** Allure reports with screenshots and logs
- **Cross-browser Support:** Chrome, Firefox, Edge
- **Localization Support:** Multi-language test execution with configurable locales
- **Configuration Management:** Centralized property-based configuration
- **Test Data Management:** Organized test data and utilities

## Key Technologies

- **TestNG** - Test framework
- **Selenide** - UI automation library
- **Retrofit** - HTTP client for API testing
- **Allure** - Advanced test reporting
- **Maven** - Build and dependency management
