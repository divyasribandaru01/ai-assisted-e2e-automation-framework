package com.aiqa.driver;

import com.aiqa.config.ConfigReader;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;
import java.util.Map;

public final class DriverFactory {
    private static final Logger LOGGER = LogManager.getLogger(DriverFactory.class);

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverFactory() {
    }

    public static void initDriver() {
        String browser = ConfigReader.get("browser").toLowerCase();
        boolean headless = ConfigReader.getBoolean("headless");
        String gridUrl = ConfigReader.get("grid.url");
        LOGGER.info("Starting {} browser; headless: {}; running on: {}",
                browser, headless, gridUrl.isBlank() ? "this machine" : gridUrl);

        // Store the driver first, so quitDriver() can close the browser if a line below fails
        WebDriver driver = createDriver(createOptions(browser, headless), gridUrl);
        DRIVER.set(driver);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        if (!headless) {
            // Headless browsers already start at 1920x1080
            driver.manage().window().maximize();
        }
    }

    private static MutableCapabilities createOptions(String browser, boolean headless) {
        return switch (browser) {
            case "firefox" -> {
                FirefoxOptions options = new FirefoxOptions();
                if (headless) options.addArguments("-headless", "--width=1920", "--height=1080");
                yield options;
            }
            case "edge" -> {
                EdgeOptions options = new EdgeOptions();
                if (headless) options.addArguments("--headless=new");
                options.addArguments("--window-size=1920,1080", "--disable-notifications",
                        "--no-sandbox", "--disable-dev-shm-usage");
                // Stops Edge's password pop-ups from blocking clicks
                options.setExperimentalOption("prefs", Map.of(
                        "credentials_enable_service", false,
                        "profile.password_manager_enabled", false,
                        "profile.password_manager_leak_detection", false));
                yield options;
            }
            default -> {
                ChromeOptions options = new ChromeOptions();
                if (headless) options.addArguments("--headless=new");
                options.addArguments("--window-size=1920,1080", "--disable-notifications",
                        "--no-sandbox", "--disable-dev-shm-usage");
                // Stops Chrome's "change your password" pop-up from blocking clicks
                options.addArguments("--guest");
                yield options;
            }
        };
    }

    private static WebDriver createDriver(MutableCapabilities options, String gridUrl) {
        if (!gridUrl.isBlank()) {
            try {
                return new RemoteWebDriver(URI.create(gridUrl).toURL(), options);
            } catch (MalformedURLException e) {
                throw new IllegalArgumentException("Invalid grid.url: " + gridUrl, e);
            }
        }
        if (options instanceof FirefoxOptions firefox) {
            return new FirefoxDriver(firefox);
        }
        if (options instanceof EdgeOptions edge) {
            return new EdgeDriver(edge);
        }
        return new ChromeDriver((ChromeOptions) options);
    }

    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("Driver not initialised. Did the @Before hook run?");
        }
        return driver;
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            LOGGER.info("Quitting WebDriver");
            driver.quit();
            DRIVER.remove();
        }
    }
}
