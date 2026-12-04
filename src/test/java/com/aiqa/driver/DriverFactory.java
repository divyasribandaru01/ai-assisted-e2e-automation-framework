package com.aiqa.driver;

import com.aiqa.config.ConfigReader;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;

/**
 * ThreadLocal WebDriver so scenarios can run in parallel safely.
 * Selenium Manager (built into Selenium 4.6+) downloads the right driver binary,
 * so no WebDriverManager dependency is needed.
 *
 * [Copilot] Skeleton suggested by Copilot Chat ("ThreadLocal driver factory for chrome,
 * firefox, edge with headless flag"). Reviewed: Copilot used the old "--headless" flag
 * for Chrome; changed to "--headless=new" and added the password-manager pop-up fix
 * that otherwise breaks the SauceDemo checkout flow.
 */
public final class DriverFactory {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverFactory() { }

    public static void initDriver() {
        String browser = ConfigReader.get("browser").toLowerCase();
        boolean headless = ConfigReader.getBoolean("headless");

        WebDriver driver = switch (browser) {
            case "firefox" -> {
                FirefoxOptions options = new FirefoxOptions();
                if (headless) options.addArguments("-headless");
                yield new FirefoxDriver(options);
            }
            case "edge" -> {
                EdgeOptions options = new EdgeOptions();
                if (headless) options.addArguments("--headless=new");
                yield new EdgeDriver(options);
            }
            default -> {
                ChromeOptions options = new ChromeOptions();
                if (headless) options.addArguments("--headless=new");
                options.addArguments("--window-size=1920,1080", "--disable-notifications",
                        "--no-sandbox", "--disable-dev-shm-usage");
                // Stops Chrome's "change your password" pop-up from blocking clicks
                options.addArguments("--guest");
                yield new ChromeDriver(options);
            }
        };

        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        driver.manage().window().maximize();
        DRIVER.set(driver);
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
            driver.quit();
            DRIVER.remove();
        }
    }
}
