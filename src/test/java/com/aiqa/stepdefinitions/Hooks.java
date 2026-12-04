package com.aiqa.stepdefinitions;

import com.aiqa.driver.DriverFactory;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

/**
 * Starts a fresh browser per scenario and attaches a screenshot to the
 * Cucumber HTML report when a scenario fails.
 *
 * [Copilot] Inline completion wrote the screenshot block after typing the comment
 * "// attach screenshot to report if scenario failed".
 */
public class Hooks {

    @Before("@ui")
    public void setUp() {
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
            DriverFactory.quitDriver();
        }
    }
}
