package com.aiqa.stepdefinitions;

import com.aiqa.driver.DriverFactory;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


public class Hooks {
    private static final Logger LOGGER = LogManager.getLogger(Hooks.class);

    @Before("@ui")
    public void setUp(Scenario scenario) {
        LOGGER.info("Starting scenario: {}", scenario.getName());
        DriverFactory.initDriver();
    }

    @After("@ui")
    public void tearDown(Scenario scenario) {
        try {
            if (scenario.isFailed()) {
                byte[] png = ((TakesScreenshot) DriverFactory.getDriver())
                        .getScreenshotAs(OutputType.BYTES);
                scenario.attach(png, "image/png", scenario.getName());
            }
        } finally {
            LOGGER.info("Scenario '{}' finished: {}", scenario.getName(), scenario.getStatus());
            DriverFactory.quitDriver();
        }
    }
}
